package br.com.lojajogos.api.dto;

import java.math.BigDecimal;

public record ItemVendaResponse(
        Long id,
        Long jogoId,
        String jogoNome,
        BigDecimal quantidade,
        BigDecimal valorUnitario,
        BigDecimal subtotal) {
}
