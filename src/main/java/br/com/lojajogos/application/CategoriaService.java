
package br.com.lojajogos.application;

import br.com.lojajogos.domain.Categoria;
import br.com.lojajogos.domain.Status;
import br.com.lojajogos.exception.RecursoDuplicadoException;
import br.com.lojajogos.exception.RecursoEmUsoException;
import br.com.lojajogos.exception.RecursoNaoEncontradoException;
import br.com.lojajogos.repository.CategoriaRepository;
import br.com.lojajogos.repository.JogoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class CategoriaService {

    private final CategoriaRepository repository;
    private final JogoRepository jogoRepository;

    public CategoriaService(
            CategoriaRepository repository,
            JogoRepository jogoRepository
    ) {
        this.repository = repository;
        this.jogoRepository = jogoRepository;
    }

    @Transactional
    public Categoria cadastrar(String nome) {
        String nomeNormalizado = nome == null ? null : nome.trim();

        if (repository.existsByNomeIgnoreCase(nomeNormalizado)) {
            throw new RecursoDuplicadoException(
                    "Nome da categoria já cadastrado"
            );
        }

        return repository.save(new Categoria(nomeNormalizado));
    }

    @Transactional(readOnly = true)
    public Categoria buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Categoria não encontrada"
                ));
    }

    @Transactional(readOnly = true)
    public Page<Categoria> listar(
            String nome,
            Status status,
            Pageable pageable
    ) {
        pageable.getSort().forEach(ordem -> {
            if (!java.util.Set.of("id", "nome", "status").contains(ordem.getProperty())) {
                throw new IllegalArgumentException(
                        "Campo de ordenação inválido: " + ordem.getProperty());
            }
        });

        Specification<Categoria> filtros =
                (root, query, cb) -> cb.conjunction();

        if (nome != null && !nome.isBlank()) {
            String trecho = "%"
                    + nome.trim().toLowerCase(Locale.ROOT)
                    + "%";

            filtros = filtros.and((root, query, cb) ->
                    cb.like(
                            cb.lower(root.get("nome")),
                            trecho
                    )
            );
        }

        if (status != null) {
            filtros = filtros.and((root, query, cb) ->
                    cb.equal(root.get("status"), status)
            );
        }

        return repository.findAll(filtros, pageable);
    }

    @Transactional
    public Categoria alterar(Long id, String nome) {
        Categoria categoria = buscarPorId(id);
        String nomeNormalizado = nome == null ? null : nome.trim();

        if (repository.existsByNomeIgnoreCaseAndIdNot(
                nomeNormalizado, id
        )) {
            throw new RecursoDuplicadoException(
                    "Nome da categoria já cadastrado"
            );
        }

        categoria.alterarNome(nomeNormalizado);
        return categoria;
    }

    @Transactional
    public Categoria alterarStatus(Long id, Status status) {
        if (status == null) {
            throw new IllegalArgumentException("Status é obrigatório");
        }

        Categoria categoria = buscarPorId(id);

        if (status == Status.ATIVO) {
            categoria.ativar();
        } else {
            categoria.inativar();
        }

        return categoria;
    }

    @Transactional
    public void excluir(Long id) {
        Categoria categoria = buscarPorId(id);

        if (jogoRepository.existsByCategoriaId(id)) {
            throw new RecursoEmUsoException(
                    "Categoria não pode ser excluída porque possui jogos"
            );
        }

        repository.delete(categoria);
        repository.flush();
    }
}
