package br.com.lojajogos.api.mapper;

import br.com.lojajogos.domain.Categoria;
import br.com.lojajogos.api.dto.CategoriaRequest;
import br.com.lojajogos.api.dto.CategoriaResponse;
import org.springframework.stereotype.Component;

@Component
public class CategoriaMapper {

    public Categoria toEntity(CategoriaRequest request) {
        return new Categoria(
            request.nome()
        );
    }

    public CategoriaResponse toResponse(Categoria categoria) {
        return new CategoriaResponse(
            categoria.getId(),
            categoria.getNome(),
            categoria.getStatus()
        );
    }
}
