package br.com.lojajogos.api.dto;

import br.com.lojajogos.domain.FuncaoColaborador;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ColaboradorRequest(
        @NotNull(message = "Pessoa é obrigatória")
        @Schema(example = "2")
        Long pessoaId,

        @NotBlank(message = "Matrícula é obrigatória")
        @Size(max = 30, message = "Matrícula deve possuir no máximo 30 caracteres")
        @Schema(example = "VEN-001")
        String matricula,

        @NotNull(message = "Função é obrigatória")
        @Schema(example = "VENDEDOR")
        FuncaoColaborador funcao,

        @NotNull(message = "Data de admissão é obrigatória")
        @Schema(example = "2026-09-29")
        LocalDate dataAdmissao) {
}
