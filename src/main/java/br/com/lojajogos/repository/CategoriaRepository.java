package br.com.lojajogos.repository;

import br.com.lojajogos.domain.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategoriaRepository
    extends JpaRepository<Categoria, Long> {

    boolean existsByNomeIgnoreCase(String nome);
    Optional<Categoria> findByNomeIgnoreCase(String nome);
}
