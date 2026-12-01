
package br.com.lojajogos.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class JogoTest {

    @Test
    void deveCriarJogoAtivoComDadosValidos() {
        Jogo jogo = novoJogo("3.000", "12.90");

        assertEquals("7890000000001", jogo.getCodigo());
        assertEquals("Minecraft", jogo.getNome());
        assertEquals(Status.ATIVO, jogo.getStatus());
        assertEquals(LocalDate.of(2026, 8, 20), jogo.getDataCadastro());
    }

    @Test
    void deveCalcularValorDoEstoque() {
        Jogo jogo = novoJogo("3.000", "12.90");

        BigDecimal valorEstoque = jogo.calcularValorEstoque();

        assertEquals(0, new BigDecimal("38.70").compareTo(valorEstoque));
    }

    @Test
    void deveReceberERetirarEstoque() {
        Jogo jogo = novoJogo("3.000", "12.90");

        jogo.receberEstoque(new BigDecimal("2.500"));
        jogo.retirarEstoque(new BigDecimal("1.000"));

        assertEquals(
                0,
                new BigDecimal("4.500").compareTo(jogo.getSaldoEstoque())
        );
    }

    @Test
    void naoDeveRetirarQuantidadeMaiorQueOSaldo() {
        Jogo jogo = novoJogo("3.000", "12.90");

        IllegalArgumentException excecao = assertThrows(
                IllegalArgumentException.class,
                () -> jogo.retirarEstoque(new BigDecimal("3.001"))
        );

        assertEquals("Saldo de estoque insuficiente", excecao.getMessage());
    }

    @Test
    void naoDeveCriarJogoComCodigoEmBranco() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Jogo(
                        "  ",
                        "Minecraft",
                        "Jogo de construção",
                        BigDecimal.ZERO,
                        new BigDecimal("12.90"),
                        BigDecimal.ZERO,
                        LocalDate.of(2026, 8, 20)
                )
        );
    }

    @Test
    void naoDeveCriarJogoComSaldoNegativo() {
        assertThrows(
                IllegalArgumentException.class,
                () -> novoJogo("-0.001", "12.90")
        );
    }

    @Test
    void deveAlterarNome() {
        Jogo jogo = novoJogo("3.000", "12.90");

        jogo.alterarNome("Minecraft Deluxe");

        assertEquals("Minecraft Deluxe", jogo.getNome());
    }

    @Test
    void deveAlterarDescricao() {
        Jogo jogo = novoJogo("3.000", "12.90");

        jogo.alterarDescricao("Edição especial");

        assertEquals("Edição especial", jogo.getDescricao());
    }

    @Test
    void deveAlterarValorUnitario() {
        Jogo jogo = novoJogo("3.000", "12.90");

        jogo.alterarValorUnitario(new BigDecimal("15.90"));

        assertEquals(
                0,
                new BigDecimal("15.90").compareTo(jogo.getValorUnitario())
        );
    }

    @Test
    void deveAlterarEstoqueMinimo() {
        Jogo jogo = novoJogo("3.000", "12.90");

        jogo.alterarEstoqueMinimo(new BigDecimal("5.000"));

        assertEquals(
                0,
                new BigDecimal("5.000").compareTo(jogo.getEstoqueMinimo())
        );
    }

    @Test
    void deveAlterarOStatusPorComportamentoExplicito() {
        Jogo jogo = novoJogo("3.000", "12.90");

        jogo.inativar();
        assertEquals(Status.INATIVO, jogo.getStatus());

        jogo.ativar();
        assertEquals(Status.ATIVO, jogo.getStatus());
    }

    private Jogo novoJogo(String saldo, String valorUnitario) {
        return new Jogo(
                "7890000000001",
                "Minecraft",
                "Jogo de construção",
                new BigDecimal(saldo),
                new BigDecimal(valorUnitario),
                new BigDecimal("1.000"),
                LocalDate.of(2026, 8, 20)
        );
    }
}
