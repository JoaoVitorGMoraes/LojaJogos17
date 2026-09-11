package br.com.lojajogos.api.dto;

import br.com.lojajogos.domain.Status;

public record CategoriaResponse(
    Long id,
    String nome,
    Status status
) {
}
