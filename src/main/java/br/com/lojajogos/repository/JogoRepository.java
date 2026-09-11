package br.com.lojajogos.repository;

import br.com.lojajogos.domain.Jogo;
import br.com.lojajogos.domain.Status;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface JogoRepository extends JpaRepository<Jogo, Long> {

    Optional<Jogo> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);

    @EntityGraph(attributePaths = {"categoria", "desenvolvedora"})
    Optional<Jogo> findComCategoriaEDesenvolvedoraById(Long id);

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
