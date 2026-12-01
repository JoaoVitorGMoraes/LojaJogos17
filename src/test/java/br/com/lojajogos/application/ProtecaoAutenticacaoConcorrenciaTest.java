package br.com.lojajogos.application;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Atividade autônoma da aula 17: duas falhas simultâneas para o mesmo login.
 *
 * Sem @Transactional: cada falha roda na própria transação, como duas requisições reais.
 * O lock pessimista (SELECT ... FOR UPDATE em buscarParaAtualizacao) faz a segunda transação
 * esperar a primeira terminar e ler o contador já atualizado. Sem o lock, as duas leriam
 * "3 falhas", gravariam "4" e uma atualização seria perdida.
 */
@SpringBootTest
@ActiveProfiles("test")
class ProtecaoAutenticacaoConcorrenciaTest {

    @Autowired
    private ProtecaoAutenticacaoService service;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void duasFalhasSimultaneasDevemSomarCincoEAtivarUmUnicoBloqueio() throws Exception {
        String login = "concorrente." + System.nanoTime();
        String hash = sha256(login);

        // 1) proteção com três falhas
        for (int i = 0; i < 3; i++) {
            service.registrarFalha(login, "127.0.0.1");
        }

        // 2) e 3) duas transações coordenadas, cada uma registrando uma falha
        CountDownLatch largada = new CountDownLatch(1);
        // Java 17: ExecutorService ainda não é AutoCloseable (isso chegou no Java 19)
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Future<?> primeira = executor.submit(() -> falharAposSinal(login, largada));
            Future<?> segunda = executor.submit(() -> falharAposSinal(login, largada));
            largada.countDown();
            primeira.get(15, TimeUnit.SECONDS);
            segunda.get(15, TimeUnit.SECONDS);
        } finally {
            executor.shutdown();
        }

        // 4) o resultado final é cinco, não quatro
        Integer falhas = jdbc.queryForObject(
                "select falhas_consecutivas from protecao_autenticacao where chave_login = ?",
                Integer.class, hash);
        assertEquals(5, falhas);

        // 5) apenas um evento de ativação do bloqueio
        Integer ativacoes = jdbc.queryForObject(
                "select count(*) from evento_seguranca where tipo = 'BLOQUEIO_TEMPORARIO_ATIVADO' "
                        + "and identificador_hash = ?",
                Integer.class, hash);
        assertEquals(1, ativacoes);
    }

    private Void falharAposSinal(String login, CountDownLatch largada) throws InterruptedException {
        largada.await();
        service.registrarFalha(login, "127.0.0.1");
        return null;
    }

    private static String sha256(String login) throws Exception {
        byte[] hash = MessageDigest.getInstance("SHA-256")
                .digest(login.trim().toLowerCase().getBytes(StandardCharsets.UTF_8));
        return HexFormat.of().formatHex(hash);
    }
}
