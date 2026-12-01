package br.com.lojajogos.api.mapper;

import br.com.lojajogos.api.dto.ColaboradorResponse;
import br.com.lojajogos.domain.Colaborador;
import br.com.lojajogos.domain.Pessoa;
import org.springframework.stereotype.Component;

@Component
public class ColaboradorMapper {

    public ColaboradorResponse toResponse(Colaborador colaborador) {
        Pessoa pessoa = colaborador.getPessoa();
        return new ColaboradorResponse(
                colaborador.getId(),
                pessoa.getId(),
                pessoa.getNome(),
                pessoa.getEmail(),
                pessoa.getCpf(),
                pessoa.getStatus(),
                colaborador.getMatricula(),
                colaborador.getFuncao(),
                colaborador.getDataAdmissao());
    }
}
