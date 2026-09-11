package domain;

import br.com.lojajogos.domain.Jogo;
import br.com.lojajogos.domain.Status;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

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
            new BigDecimal("4.500").compareTo(jogo.getSaldoEstoque()));
    }

    @Test
    void naoDeveRetirarQuantidadeMaiorQueOSaldo() {
        Jogo jogo = novoJogo("3.000", "12.90");

        IllegalArgumentException excecao = assertThrows(
            IllegalArgumentException.class,
            () -> jogo.retirarEstoque(new BigDecimal("3.001")));

        assertEquals(
            "Saldo de estoque insuficiente",
            excecao.getMessage());
    }

    @Test
    void naoDeveCriarJogoComCodigoEmBranco() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new Jogo(
                "  ",
                "Minecraft",
                BigDecimal.ZERO,
                new BigDecimal("12.90"),
                LocalDate.of(2026, 8, 20)));
    }

    @Test
    void naoDeveCriarJogoComSaldoNegativo() {
        assertThrows(
            IllegalArgumentException.class,
            () -> novoJogo("-0.001", "12.90"));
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
            new BigDecimal(saldo),
            new BigDecimal(valorUnitario),
            LocalDate.of(2026, 8, 20));
    }
}
