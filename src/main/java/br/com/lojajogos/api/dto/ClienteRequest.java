package br.com.lojajogos.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ClienteRequest(
        @NotNull(message = "Pessoa é obrigatória")
        @Schema(example = "1")
        Long pessoaId,

        @Size(max = 30, message = "Telefone deve possuir no máximo 30 caracteres")
        @Schema(example = "(17) 99999-0000")
        String telefone) {
}
