package br.com.lojajogos.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record VendaRequest(
        @NotNull(message = "Cliente é obrigatório")
        @Schema(example = "1")
        Long clienteId,

        @NotNull(message = "Vendedor é obrigatório")
        @Schema(example = "1")
        Long vendedorId) {
}
