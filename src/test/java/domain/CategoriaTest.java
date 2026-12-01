
package br.com.lojajogos.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class CategoriaTest {

    @Test
    void deveAdicionarJogoEManejarOsDoisLadosDaAssociacao() {
        Categoria categoria = new Categoria("RPG");
        Jogo jogo = novoJogo("7890000000001");

        categoria.adicionarJogo(jogo);

        assertEquals(1, categoria.getJogos().size());
        assertSame(jogo, categoria.getJogos().get(0));
        assertSame(categoria, jogo.getCategoria());
    }

    @Test
    void naoDeveAdicionarJogoNulo() {
        Categoria categoria = new Categoria("RPG");

        assertThrows(
                NullPointerException.class,
                () -> categoria.adicionarJogo(null)
        );
    }

    @Test
    void naoDeveAdicionarDoisJogosComOMesmoCodigo() {
        Categoria categoria = new Categoria("RPG");

        categoria.adicionarJogo(novoJogo("7890000000001"));

        IllegalArgumentException excecao = assertThrows(
                IllegalArgumentException.class,
                () -> categoria.adicionarJogo(
                        novoJogo("7890000000001"))
        );

        assertEquals(
                "Código já utilizado na categoria",
                excecao.getMessage()
        );
    }

    @Test
    void devePermitirTrocarJogoDeCategoria() {
        Categoria categoriaOriginal = new Categoria("RPG");
        Categoria novaCategoria = new Categoria("Ação");
        Jogo jogo = novoJogo("7890000000001");

        categoriaOriginal.adicionarJogo(jogo);
        novaCategoria.adicionarJogo(jogo);

        assertTrue(categoriaOriginal.getJogos().isEmpty());
        assertEquals(1, novaCategoria.getJogos().size());
        assertSame(novaCategoria, jogo.getCategoria());
    }

    @Test
    void naoDeveExporUmaListaInternaModificavel() {
        Categoria categoria = new Categoria("RPG");

        categoria.adicionarJogo(novoJogo("7890000000001"));

        assertThrows(
                UnsupportedOperationException.class,
                () -> categoria.getJogos()
                        .add(novoJogo("7890000000002"))
        );
    }

    private Jogo novoJogo(String codigo) {
        return new Jogo(
                codigo,
                "Minecraft",
                "Jogo de construção",
                new BigDecimal("3.000"),
                new BigDecimal("12.90"),
                new BigDecimal("1.000"),
                LocalDate.of(2026, 8, 20)
        );
    }
}
