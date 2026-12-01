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
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class VendaServiceTest {

    private static final AtomicInteger SEQUENCIA = new AtomicInteger(100_000);

    @Autowired private VendaService vendaService;
    @Autowired private PessoaRepository pessoaRepository;
    @Autowired private ClienteRepository clienteRepository;
    @Autowired private ColaboradorRepository colaboradorRepository;
    @Autowired private CategoriaRepository categoriaRepository;
    @Autowired private JogoRepository jogoRepository;

    @Test
    void deveFinalizarVendaEBaixarEstoque() {
        Cliente cliente = novoCliente();
        Colaborador vendedor = novoColaborador(FuncaoColaborador.VENDEDOR);
        Jogo jogo = novoJogo("10.000");

        Venda venda = vendaService.cadastrar(cliente.getId(), vendedor.getId());
        vendaService.adicionarItem(venda.getId(), jogo.getId(), new BigDecimal("3.000"));
        Venda finalizada = vendaService.finalizar(venda.getId());

        assertEquals(StatusVenda.FINALIZADA, finalizada.getStatus());
        assertEquals(0, new BigDecimal("7.000").compareTo(jogo.getSaldoEstoque()));
        assertEquals(new BigDecimal("149.70"), finalizada.calcularTotal());
    }

    @Test
    void naoDeveFinalizarComSaldoInsuficiente() {
        Venda venda = vendaService.cadastrar(
                novoCliente().getId(), novoColaborador(FuncaoColaborador.GERENTE).getId());
        Jogo jogo = novoJogo("1.000");
        vendaService.adicionarItem(venda.getId(), jogo.getId(), new BigDecimal("2.000"));

        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                () -> vendaService.finalizar(venda.getId()));

        assertEquals("Saldo de estoque insuficiente", erro.getMessage());
    }

    @Test
    void colaboradorSemFuncaoDeVendaNaoPodeVender() {
        Long clienteId = novoCliente().getId();
        Long estoquistaId = novoColaborador(FuncaoColaborador.ESTOQUISTA).getId();

        assertThrows(IllegalArgumentException.class, () -> vendaService.cadastrar(clienteId, estoquistaId));
    }

    @Test
    void naoDeveIncluirJogoRepetido() {
        Venda venda = vendaService.cadastrar(
                novoCliente().getId(), novoColaborador(FuncaoColaborador.VENDEDOR).getId());
        Jogo jogo = novoJogo("5.000");
        vendaService.adicionarItem(venda.getId(), jogo.getId(), BigDecimal.ONE);

        assertThrows(IllegalArgumentException.class,
                () -> vendaService.adicionarItem(venda.getId(), jogo.getId(), BigDecimal.ONE));
    }

    private Pessoa novaPessoa() {
        int n = SEQUENCIA.incrementAndGet();
        return pessoaRepository.save(new Pessoa(
                "Pessoa " + n, "pessoa" + n + "@teste.com",
                DocumentosTeste.cpf(String.format("%09d", n)), LocalDate.now()));
    }

    private Cliente novoCliente() {
        return clienteRepository.save(new Cliente(novaPessoa(), "(17) 90000-0000"));
    }

    private Colaborador novoColaborador(FuncaoColaborador funcao) {
        return colaboradorRepository.save(new Colaborador(
                novaPessoa(), "MAT-" + SEQUENCIA.incrementAndGet(), funcao, LocalDate.now()));
    }

    private Jogo novoJogo(String saldo) {
        Categoria categoria = categoriaRepository.save(new Categoria("Categoria venda " + SEQUENCIA.incrementAndGet()));
        Jogo jogo = new Jogo("VENDA-" + SEQUENCIA.incrementAndGet(), "Jogo de venda", "Descrição",
                new BigDecimal(saldo), new BigDecimal("49.90"), LocalDate.now());
        categoria.adicionarJogo(jogo);
        return jogoRepository.save(jogo);
    }
}
