
package br.com.lojajogos.api.dto;

import br.com.lojajogos.domain.Status;
import jakarta.validation.constraints.NotNull;

public record StatusRequest(
        @NotNull(message = "Status é obrigatório")
        Status status
) {
}
