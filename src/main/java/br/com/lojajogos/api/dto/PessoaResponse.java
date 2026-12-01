package br.com.lojajogos.api.dto;

import br.com.lojajogos.domain.Status;

import java.time.LocalDate;

public record PessoaResponse(
        Long id,
        String nome,
        String email,
        String cpf,
        LocalDate dataCadastro,
        Status status) {
}
