package br.com.lojajogos.api.mapper;

import br.com.lojajogos.domain.Desenvolvedora;
import br.com.lojajogos.api.dto.DesenvolvedoraRequest;
import br.com.lojajogos.api.dto.DesenvolvedoraResponse;
import org.springframework.stereotype.Component;

@Component
public class DesenvolvedoraMapper {

    public Desenvolvedora toEntity(DesenvolvedoraRequest request) {
        return new Desenvolvedora(
            request.nome(),
            request.cnpj()
        );
    }

    public DesenvolvedoraResponse toResponse(Desenvolvedora desenvolvedora) {
        return new DesenvolvedoraResponse(
            desenvolvedora.getId(),
            desenvolvedora.getNome(),
            desenvolvedora.getCnpj(),
            desenvolvedora.getStatus()
        );
    }
}
