package br.com.lojajogos.application;

import br.com.lojajogos.config.AdministradorInicialProperties;
import br.com.lojajogos.domain.ContaAcesso;
import br.com.lojajogos.domain.PerfilAcesso;
import br.com.lojajogos.support.DocumentosTeste;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AdministradorInicialServiceTest {

    @Autowired
    private AdministradorInicialService service;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void deveCriarAdministradorInicialUmaUnicaVez() {
        // O cenário exige um banco sem administrador ativo. Como o banco de testes é
        // reaproveitado entre execuções, os administradores existentes são bloqueados
        // apenas dentro desta transação (o @Transactional desfaz tudo no final).
        jdbc.update("""
                update conta_acesso set status = 'BLOQUEADA'
                where status = 'ATIVA'
                  and id in (select conta_acesso_id from conta_acesso_perfil where perfil = 'ADMINISTRADOR')
                """);

        String sufixo = String.valueOf(System.nanoTime());
        String cpf = DocumentosTeste.cpf(String.format("%09d", ThreadLocalRandom.current().nextInt(1, 999_999_999)));
        AdministradorInicialProperties properties =
                new AdministradorInicialProperties(
                        true,
                        "Administradora Inicial",
                        "administradora." + sufixo + "@example.com",
                        cpf,
                        "administradora." + sufixo,
                        "senha-inicial-segura-2026");

        Optional<ContaAcesso> criada = service.criarSeNecessario(properties);

        assertTrue(criada.isPresent());
        assertTrue(criada.orElseThrow().possuiPerfil(PerfilAcesso.OPERADOR));
        assertTrue(criada.orElseThrow().possuiPerfil(PerfilAcesso.ADMINISTRADOR));
        assertTrue(service.criarSeNecessario(properties).isEmpty());
    }
}
