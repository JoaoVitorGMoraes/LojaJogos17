package br.com.lojajogos.api.dto;

import br.com.lojajogos.domain.Status;

public record ClienteResponse(
        Long id,
        Long pessoaId,
        String nome,
        String email,
        String cpf,
        String telefone,
        Status status) {
}
