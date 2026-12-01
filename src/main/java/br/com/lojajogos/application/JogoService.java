
package br.com.lojajogos.application;

import br.com.lojajogos.domain.Categoria;
import br.com.lojajogos.domain.Desenvolvedora;
import br.com.lojajogos.domain.Jogo;
import br.com.lojajogos.domain.Status;
import br.com.lojajogos.exception.RecursoDuplicadoException;
import br.com.lojajogos.exception.RecursoNaoEncontradoException;
import br.com.lojajogos.repository.CategoriaRepository;
import br.com.lojajogos.repository.DesenvolvedoraRepository;
import br.com.lojajogos.repository.JogoRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Set;

@Service
public class JogoService {

    private final JogoRepository jogoRepository;
    private final CategoriaRepository categoriaRepository;
    private final DesenvolvedoraRepository desenvolvedoraRepository;
    private final EntityManager entityManager;

    public JogoService(
            JogoRepository jogoRepository,
            CategoriaRepository categoriaRepository,
            DesenvolvedoraRepository desenvolvedoraRepository,
            EntityManager entityManager
    ) {
        this.jogoRepository = jogoRepository;
        this.categoriaRepository = categoriaRepository;
        this.desenvolvedoraRepository = desenvolvedoraRepository;
        this.entityManager = entityManager;
    }

    @Transactional
    public Jogo cadastrar(
            Jogo jogo,
            Long categoriaId,
            Long desenvolvedoraId
    ) {
        if (jogoRepository.existsByCodigo(jogo.getCodigo())) {
            throw new RecursoDuplicadoException("Código já cadastrado");
        }

        Categoria categoria = buscarCategoria(categoriaId);
        categoria.adicionarJogo(jogo);

        if (desenvolvedoraId != null) {
            Desenvolvedora desenvolvedora =
                    buscarDesenvolvedora(desenvolvedoraId);
            jogo.alterarDesenvolvedora(desenvolvedora);
        }

        return jogoRepository.save(jogo);
    }

    @Transactional(readOnly = true)
    public Jogo buscarPorId(Long id) {
        return jogoRepository.findComCategoriaEDesenvolvedoraById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Jogo não encontrado"
                ));
    }

    @Transactional(readOnly = true)
    public Page<Jogo> listar(
            String descricao,
            Status status,
            Long categoriaId,
            Long desenvolvedoraId,
            Boolean abaixoEstoqueMinimo,
            Pageable pageable
    ) {
        validarOrdenacao(pageable, Set.of(
                "id",
                "codigo",
                "nome",
                "descricao",
                "saldoEstoque",
                "valorUnitario",
                "estoqueMinimo",
                "dataCadastro",
                "status"
        ));

        Specification<Jogo> filtros =
                (root, query, cb) -> cb.conjunction();

        if (descricao != null && !descricao.isBlank()) {
            String trecho = "%"
                    + descricao.trim().toLowerCase(Locale.ROOT)
                    + "%";

            filtros = filtros.and((root, query, cb) ->
                    cb.like(
                            cb.lower(root.get("descricao")),
                            trecho
                    )
            );
        }

        if (status != null) {
            filtros = filtros.and((root, query, cb) ->
                    cb.equal(root.get("status"), status)
            );
        }

        if (categoriaId != null) {
            filtros = filtros.and((root, query, cb) ->
                    cb.equal(
                            root.get("categoria").get("id"),
                            categoriaId
                    )
            );
        }

        if (desenvolvedoraId != null) {
            filtros = filtros.and((root, query, cb) ->
                    cb.equal(
                            root.get("desenvolvedora").get("id"),
                            desenvolvedoraId
                    )
            );
        }

        if (Boolean.TRUE.equals(abaixoEstoqueMinimo)) {
            filtros = filtros.and((root, query, cb) ->
                    cb.lessThan(
                            root.get("saldoEstoque"),
                            root.get("estoqueMinimo")
                    )
            );
        }

        return jogoRepository.findAll(filtros, pageable);
    }

    @Transactional
    public Jogo alterarStatus(Long id, Status status) {
        if (status == null) {
            throw new IllegalArgumentException("Status é obrigatório");
        }

        Jogo jogo = buscarPorId(id);

        if (status == Status.ATIVO) {
            jogo.ativar();
        } else {
            jogo.inativar();
        }

        return jogo;
    }

    @Transactional
    public Jogo receberEstoque(Long id, BigDecimal quantidade) {
        Jogo jogo = buscarPorId(id);
        // SELECT ... FOR UPDATE: relê o saldo atual e bloqueia a linha até o commit
        entityManager.refresh(jogo, LockModeType.PESSIMISTIC_WRITE);
        jogo.receberEstoque(quantidade);
        return jogo;
    }

    @Transactional
    public Jogo retirarEstoque(Long id, BigDecimal quantidade) {
        Jogo jogo = buscarPorId(id);
        entityManager.refresh(jogo, LockModeType.PESSIMISTIC_WRITE);
        jogo.retirarEstoque(quantidade);
        return jogo;
    }

    @Transactional
    public Jogo alterar(
            Long id,
            String descricao,
            BigDecimal valorUnitario,
            BigDecimal estoqueMinimo,
            Long categoriaId,
            Long desenvolvedoraId
    ) {
        Jogo jogo = buscarPorId(id);
        Categoria categoria = buscarCategoria(categoriaId);

        Desenvolvedora desenvolvedora = desenvolvedoraId == null
                ? null
                : buscarDesenvolvedora(desenvolvedoraId);

        jogo.alterarDescricao(descricao);
        jogo.alterarValorUnitario(valorUnitario);
        jogo.alterarEstoqueMinimo(estoqueMinimo);
        jogo.alterarCategoria(categoria);
        jogo.alterarDesenvolvedora(desenvolvedora);

        return jogo;
    }

    @Transactional
    public void excluir(Long id) {
        Jogo jogo = buscarPorId(id);
        jogoRepository.delete(jogo);
        // flush antecipa violações de chave estrangeira para dentro do método
        jogoRepository.flush();
    }

    private void validarOrdenacao(
            Pageable pageable,
            Set<String> camposPermitidos
    ) {
        pageable.getSort().forEach(ordem -> {
            if (!camposPermitidos.contains(ordem.getProperty())) {
                throw new IllegalArgumentException(
                        "Campo de ordenação inválido: "
                                + ordem.getProperty()
                );
            }
        });
    }

    private Categoria buscarCategoria(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Categoria não encontrada"
                ));
    }

    private Desenvolvedora buscarDesenvolvedora(Long id) {
        return desenvolvedoraRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Desenvolvedora não encontrada"
                ));
    }
}
