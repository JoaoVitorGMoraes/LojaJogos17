package br.com.lojajogos.api.mapper;

import br.com.lojajogos.api.dto.ClienteResponse;
import br.com.lojajogos.domain.Cliente;
import br.com.lojajogos.domain.Pessoa;
import org.springframework.stereotype.Component;

@Component
public class ClienteMapper {

    public ClienteResponse toResponse(Cliente cliente) {
        Pessoa pessoa = cliente.getPessoa();
        return new ClienteResponse(
                cliente.getId(),
                pessoa.getId(),
                pessoa.getNome(),
                pessoa.getEmail(),
                pessoa.getCpf(),
                cliente.getTelefone(),
                pessoa.getStatus());
    }
}
