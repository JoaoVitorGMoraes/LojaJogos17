package br.com.lojajogos.api.dto;

import br.com.lojajogos.domain.FuncaoColaborador;
import br.com.lojajogos.domain.Status;

import java.time.LocalDate;

public record ColaboradorResponse(
        Long id,
        Long pessoaId,
        String nome,
        String email,
        String cpf,
        Status status,
        String matricula,
        FuncaoColaborador funcao,
        LocalDate dataAdmissao) {
}
