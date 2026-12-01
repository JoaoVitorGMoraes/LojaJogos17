
package br.com.lojajogos.repository;

import br.com.lojajogos.domain.Jogo;
import br.com.lojajogos.domain.Status;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Optional;

public interface JogoRepository extends
        JpaRepository<Jogo, Long>,
        JpaSpecificationExecutor<Jogo> {

    Optional<Jogo> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);

    boolean existsByCategoriaId(Long categoriaId);

    @EntityGraph(attributePaths = {"categoria", "desenvolvedora"})
    Optional<Jogo> findComCategoriaEDesenvolvedoraById(Long id);

    @EntityGraph(attributePaths = {"categoria", "desenvolvedora"})
    @Override
    Page<Jogo> findAll(Specification<Jogo> specification, Pageable pageable);

    @Query("""
        SELECT p
        FROM Jogo p
        JOIN FETCH p.categoria
        LEFT JOIN FETCH p.desenvolvedora
        """)
    List<Jogo> findAllComCategoriaEDesenvolvedora();

    List<Jogo> findByCategoriaId(Long categoriaId);

    List<Jogo> findByStatus(Status status);
}
