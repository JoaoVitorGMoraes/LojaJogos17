package br.com.lojajogos.repository;

import br.com.lojajogos.domain.Desenvolvedora;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DesenvolvedoraRepository
    extends JpaRepository<Desenvolvedora, Long> {

    boolean existsByCnpj(String cnpj);
}
