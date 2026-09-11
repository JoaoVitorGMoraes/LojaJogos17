package br.com.lojajogos.application;

import br.com.lojajogos.domain.Desenvolvedora;
import br.com.lojajogos.exception.RecursoDuplicadoException;
import br.com.lojajogos.exception.RecursoNaoEncontradoException;
import br.com.lojajogos.repository.DesenvolvedoraRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DesenvolvedoraService {

    private final DesenvolvedoraRepository desenvolvedoraRepository;

    public DesenvolvedoraService(DesenvolvedoraRepository desenvolvedoraRepository) {
        this.desenvolvedoraRepository = desenvolvedoraRepository;
    }

    @Transactional
    public Desenvolvedora cadastrar(Desenvolvedora desenvolvedora) {

        if (desenvolvedoraRepository.existsByCnpj(desenvolvedora.getCnpj())) {
            throw new RecursoDuplicadoException(
                "CNPJ já cadastrado");
        }

        return desenvolvedoraRepository.save(desenvolvedora);
    }

    @Transactional(readOnly = true)
    public Desenvolvedora buscarPorId(Long id) {
        return desenvolvedoraRepository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException(
                "Desenvolvedora não encontrada"));
    }

    @Transactional(readOnly = true)
    public List<Desenvolvedora> listar() {
        return desenvolvedoraRepository.findAll();
    }
}
