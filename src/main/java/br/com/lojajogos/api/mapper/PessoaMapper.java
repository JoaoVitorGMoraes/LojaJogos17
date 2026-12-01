package br.com.lojajogos.api.mapper;

import br.com.lojajogos.api.dto.PessoaRequest;
import br.com.lojajogos.api.dto.PessoaResponse;
import br.com.lojajogos.domain.Pessoa;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class PessoaMapper {

    public Pessoa toEntity(PessoaRequest request) {
        return new Pessoa(request.nome(), request.email(), request.cpf(), LocalDate.now());
    }

    public PessoaResponse toResponse(Pessoa pessoa) {
        return new PessoaResponse(
                pessoa.getId(),
                pessoa.getNome(),
                pessoa.getEmail(),
                pessoa.getCpf(),
                pessoa.getDataCadastro(),
                pessoa.getStatus());
    }
}
