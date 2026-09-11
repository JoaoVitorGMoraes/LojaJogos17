package br.com.lojajogos.application;

import br.com.lojajogos.domain.Desenvolvedora;
import br.com.lojajogos.domain.Categoria;
import br.com.lojajogos.domain.Jogo;
import br.com.lojajogos.exception.RecursoDuplicadoException;
import br.com.lojajogos.exception.RecursoNaoEncontradoException;
import br.com.lojajogos.repository.DesenvolvedoraRepository;
import br.com.lojajogos.repository.CategoriaRepository;
import br.com.lojajogos.repository.JogoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class JogoService {

    private final JogoRepository jogoRepository;
    private final CategoriaRepository categoriaRepository;
    private final DesenvolvedoraRepository desenvolvedoraRepository;

    public JogoService(
        JogoRepository jogoRepository,
        CategoriaRepository categoriaRepository,
        DesenvolvedoraRepository desenvolvedoraRepository) {

        this.jogoRepository = jogoRepository;
        this.categoriaRepository = categoriaRepository;
        this.desenvolvedoraRepository = desenvolvedoraRepository;
    }

    @Transactional
    public Jogo cadastrar(
        Jogo jogo,
        Long categoriaId,
        Long desenvolvedoraId) {

        if (jogoRepository.existsByCodigo(
            jogo.getCodigo())) {

            throw new RecursoDuplicadoException(
                "Código já cadastrado");
        }

        Categoria categoria = categoriaRepository.findById(categoriaId)
            .orElseThrow(() -> new RecursoNaoEncontradoException(
                "Categoria não encontrada"));

        categoria.adicionarJogo(jogo);

        if (desenvolvedoraId != null) {
            Desenvolvedora desenvolvedora = desenvolvedoraRepository.findById(desenvolvedoraId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                    "Desenvolvedora não encontrada"));

            jogo.associarDesenvolvedora(desenvolvedora);
        }

        return jogoRepository.save(jogo);
    }

    @Transactional(readOnly = true)
    public Jogo buscarPorId(Long id) {
        return jogoRepository.findComCategoriaEDesenvolvedoraById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException(
                "Jogo não encontrado"));
    }

    @Transactional(readOnly = true)
    public List<Jogo> listar() {
        return jogoRepository.findAllComCategoriaEDesenvolvedora();
    }
}
