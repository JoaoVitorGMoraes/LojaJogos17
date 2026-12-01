package br.com.lojajogos.api.dto;

import br.com.lojajogos.domain.StatusVenda;

import java.time.LocalDateTime;

public record VendaResumoResponse(
        Long id,
        Long clienteId,
        String clienteNome,
        Long vendedorId,
        String vendedorNome,
        LocalDateTime dataVenda,
        StatusVenda status) {
}
