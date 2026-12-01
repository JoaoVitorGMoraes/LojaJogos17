package br.com.lojajogos.application;

import org.springframework.data.domain.Pageable;

import java.util.Set;

/**
 * Lista branca de campos de ordenação: impede ordenar por atributos internos ou inexistentes.
 */
final class OrdenacaoValidator {

    private OrdenacaoValidator() {
    }

    static void validar(Pageable pageable, Set<String> permitidos) {
        pageable.getSort().forEach(ordem -> {
            if (!permitidos.contains(ordem.getProperty())) {
                throw new IllegalArgumentException("Campo de ordenação inválido: " + ordem.getProperty());
            }
        });
    }
}
