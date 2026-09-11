package domain;

import br.com.lojajogos.domain.Categoria;
import br.com.lojajogos.domain.Jogo;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CategoriaTest {

    @Test
    void deveAdicionarJogoEManejarOsDoisLadosDaAssociacao() {
        Categoria categoria = new Categoria("RPG");
        Jogo jogo = novoJogo("7890000000001");

        categoria.adicionarJogo(jogo);

        assertEquals(1, categoria.getJogos().size());
        assertSame(jogo, categoria.getJogos().getFirst());
        assertSame(categoria, jogo.getCategoria());
    }

    @Test
    void naoDeveAdicionarJogoNulo() {
        Categoria categoria = new Categoria("RPG");

        assertThrows(
            NullPointerException.class,
            () -> categoria.adicionarJogo(null));
    }

    @Test
    void naoDeveAdicionarDoisJogosComOMesmoCodigo() {
        Categoria categoria = new Categoria("RPG");

        categoria.adicionarJogo(novoJogo("7890000000001"));

        IllegalArgumentException excecao = assertThrows(
            IllegalArgumentException.class,
            () -> categoria.adicionarJogo(
                novoJogo("7890000000001")));

        assertEquals(
            "Código já utilizado na categoria",
            excecao.getMessage());
    }

    @Test
    void naoDevePermitirQueJogoPertençaADuasCategorias() {
        Categoria papelaria = new Categoria("RPG");
        Categoria materialEscolar =
            new Categoria("Ação");

        Jogo jogo = novoJogo("7890000000001");

        papelaria.adicionarJogo(jogo);

        IllegalStateException excecao = assertThrows(
            IllegalStateException.class,
            () -> materialEscolar.adicionarJogo(jogo));

        assertEquals(
            "Jogo já pertence a outra categoria",
            excecao.getMessage());
    }

    @Test
    void naoDeveExporUmaListaInternaModificavel() {
        Categoria categoria = new Categoria("RPG");
        Jogo jogo = novoJogo("7890000000001");

        categoria.adicionarJogo(jogo);

        assertThrows(
            UnsupportedOperationException.class,
            () -> categoria.getJogos()
                .add(novoJogo("7890000000002")));
    }

    private Jogo novoJogo(String codigo) {
        return new Jogo(
            codigo,
            "Minecraft",
            new BigDecimal("3.000"),
            new BigDecimal("12.90"),
            LocalDate.of(2026, 8, 20));
    }
}
