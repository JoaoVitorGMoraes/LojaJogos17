package br.com.lojajogos.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ItemVendaRequest(
        @NotNull(message = "Jogo é obrigatório")
        @Schema(example = "1")
        Long jogoId,

        @NotNull(message = "Quantidade é obrigatória")
        @DecimalMin(value = "0.001", message = "Quantidade deve ser maior que zero")
        @Digits(integer = 15, fraction = 3, message = "Quantidade possui formato inválido")
        @Schema(example = "1.000")
        BigDecimal quantidade) {
}
