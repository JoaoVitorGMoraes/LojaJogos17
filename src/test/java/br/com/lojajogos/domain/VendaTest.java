package br.com.lojajogos.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class VendaTest {

    @Test
    void deveCalcularTotalComPrecoHistorico() {
        Venda venda = novaVenda();
        Jogo jogo = novoJogo("VT-001", "59.90");

        venda.adicionarItem(jogo, new BigDecimal("2.000"));
        jogo.alterarValorUnitario(new BigDecimal("99.90"));

        // o item guarda o preço do momento em que foi incluído
        assertEquals(new BigDecimal("119.80"), venda.calcularTotal());
    }

    @Test
    void naoDeveFinalizarVendaSemItens() {
        assertThrows(IllegalArgumentException.class, () -> novaVenda().finalizar());
    }

    @Test
    void naoDeveAlterarVendaFinalizada() {
        Venda venda = novaVenda();
        venda.adicionarItem(novoJogo("VT-002", "10.00"), BigDecimal.ONE);
        venda.finalizar();

        assertThrows(IllegalStateException.class, venda::cancelar);
    }

    private Venda novaVenda() {
        Pessoa cliente = new Pessoa("Cliente", "cliente@exemplo.com", "52998224725", LocalDate.now());
        Pessoa vendedor = new Pessoa("Vendedor", "vendedor@exemplo.com", "11144477735", LocalDate.now());
        return new Venda(
                new Cliente(cliente, null),
                new Colaborador(vendedor, "VEN-1", FuncaoColaborador.VENDEDOR, LocalDate.now()),
                LocalDateTime.now());
    }

    private Jogo novoJogo(String codigo, String valor) {
        return new Jogo(codigo, "Jogo " + codigo, "Descrição", new BigDecimal("5.000"),
                new BigDecimal(valor), LocalDate.now());
    }
}
