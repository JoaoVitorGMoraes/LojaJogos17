package br.com.lojajogos.api.dto;

import br.com.lojajogos.domain.Status;

public record DesenvolvedoraResponse(
    Long id,
    String nome,
    String cnpj,
    Status status
) {
}
