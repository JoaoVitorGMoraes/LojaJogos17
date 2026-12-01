package br.com.lojajogos.application;

import br.com.lojajogos.domain.Categoria;
import br.com.lojajogos.domain.Cliente;
import br.com.lojajogos.domain.Colaborador;
import br.com.lojajogos.domain.FuncaoColaborador;
import br.com.lojajogos.domain.Jogo;
import br.com.lojajogos.domain.Pessoa;
import br.com.lojajogos.domain.StatusVenda;
import br.com.lojajogos.domain.Venda;
import br.com.lojajogos.repository.CategoriaRepository;
import br.com.lojajogos.repository.ClienteRepository;
import br.com.lojajogos.repository.ColaboradorRepository;
import br.com.lojajogos.repository.JogoRepository;
import br.com.lojajogos.repository.PessoaRepository;
import br.com.lojajogos.support.DocumentosTeste;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Sem @Transactional de propósito: cada finalização precisa rodar na sua própria
 * transação, como aconteceria com duas requisições HTTP simultâneas.
 */
@SpringBootTest
@ActiveProfiles("test")
class VendaConcorrenciaTest {

    @Autowired private VendaService vendaService;
    @Autowired private PessoaRepository pessoaRepository;
    @Autowired private ClienteRepository clienteRepository;
    @Autowired private ColaboradorRepository colaboradorRepository;
    @Autowired private CategoriaRepository categoriaRepository;
    @Autowired private JogoRepository jogoRepository;

    @Test
    void deveImpedirVendaAcimaDoSaldoEmFinalizacoesConcorrentes() throws Exception {
        Cliente cliente = clienteRepository.save(new Cliente(novaPessoa(), null));
        Colaborador vendedor = colaboradorRepository.save(new Colaborador(
                novaPessoa(), "CONC-" + System.nanoTime(), FuncaoColaborador.VENDEDOR, LocalDate.now()));
        Jogo jogo = novoJogo("5.000");

        Venda primeira = criarVendaComItem(cliente, vendedor, jogo, "4.000");
        Venda segunda = criarVendaComItem(cliente, vendedor, jogo, "4.000");

        CountDownLatch inicioSimultaneo = new CountDownLatch(1);
        List<Resultado> resultados;
        // Java 17: ExecutorService ainda não é AutoCloseable (isso chegou no Java 19)
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Future<Resultado> r1 = executor.submit(() -> finalizarAposSinal(primeira.getId(), inicioSimultaneo));
            Future<Resultado> r2 = executor.submit(() -> finalizarAposSinal(segunda.getId(), inicioSimultaneo));
            inicioSimultaneo.countDown();
            resultados = List.of(r1.get(15, TimeUnit.SECONDS), r2.get(15, TimeUnit.SECONDS));
        } finally {
            executor.shutdown();
        }

        // exatamente uma venda vence; a outra encontra o saldo já baixado
        assertEquals(1, resultados.stream().filter(Resultado::sucesso).count());
        assertTrue(resultados.stream()
                .filter(r -> !r.sucesso())
                .allMatch(r -> "Saldo de estoque insuficiente".equals(r.mensagem())));
        assertEquals(0, new BigDecimal("1.000")
                .compareTo(jogoRepository.findById(jogo.getId()).orElseThrow().getSaldoEstoque()));

        List<StatusVenda> estados = List.of(
                vendaService.buscarPorId(primeira.getId()).getStatus(),
                vendaService.buscarPorId(segunda.getId()).getStatus());
        assertEquals(1, estados.stream().filter(StatusVenda.FINALIZADA::equals).count());
        assertEquals(1, estados.stream().filter(StatusVenda.ABERTA::equals).count());
    }

    private Venda criarVendaComItem(Cliente cliente, Colaborador vendedor, Jogo jogo, String quantidade) {
        Venda venda = vendaService.cadastrar(cliente.getId(), vendedor.getId());
        vendaService.adicionarItem(venda.getId(), jogo.getId(), new BigDecimal(quantidade));
        return venda;
    }

    private Resultado finalizarAposSinal(Long vendaId, CountDownLatch sinal) throws InterruptedException {
        sinal.await();
        try {
            vendaService.finalizar(vendaId);
            return new Resultado(true, null);
        } catch (IllegalArgumentException exception) {
            return new Resultado(false, exception.getMessage());
        }
    }

    private Pessoa novaPessoa() {
        // dados persistem entre execuções, então a base do CPF é sorteada
        String base = String.format("%09d", ThreadLocalRandom.current().nextInt(1, 999_999_999));
        String cpf = DocumentosTeste.cpf(base);
        return pessoaRepository.save(new Pessoa("Concorrência " + base, "conc" + base + "@teste.com", cpf, LocalDate.now()));
    }

    private Jogo novoJogo(String saldo) {
        long n = System.nanoTime();
        Categoria categoria = categoriaRepository.save(new Categoria("Categoria concorrência " + n));
        Jogo jogo = new Jogo("CONC-" + n, "Jogo disputado", "Descrição",
                new BigDecimal(saldo), new BigDecimal("80.00"), LocalDate.now());
        categoria.adicionarJogo(jogo);
        return jogoRepository.save(jogo);
    }

    private record Resultado(boolean sucesso, String mensagem) {
    }
}
