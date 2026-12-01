
package br.com.lojajogos.domain;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "categoria")
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status;

    @OneToMany(mappedBy = "categoria", fetch = FetchType.LAZY)
    private final List<Jogo> jogos = new ArrayList<>();

    public Categoria(String nome) {
        this.nome = validarTextoObrigatorio(
                nome,
                "Nome da categoria é obrigatório");
        this.status = Status.ATIVO;
    }

    protected Categoria() {
        this.nome = null;
        this.status = null;
    }

    public Long getId() {
        return id;
    }

    public void alterarNome(String novoNome) {
        this.nome = validarTextoObrigatorio(
                novoNome,
                "Nome da categoria é obrigatório");
    }

    public void adicionarJogo(Jogo jogo) {
        Objects.requireNonNull(jogo, "Jogo é obrigatório");
        jogo.alterarCategoria(this);
    }

    void validarInclusao(Jogo jogo) {
        Objects.requireNonNull(jogo, "Jogo é obrigatório");

        boolean codigoJaUtilizado = jogos.stream()
                .anyMatch(item -> item != jogo
                        && item.getCodigo().equals(jogo.getCodigo()));

        if (codigoJaUtilizado) {
            throw new IllegalArgumentException(
                    "Código já utilizado na categoria");
        }
    }

    void adicionarInternamente(Jogo jogo) {
        if (!jogos.contains(jogo)) {
            jogos.add(jogo);
        }
    }

    void removerInternamente(Jogo jogo) {
        jogos.remove(jogo);
    }

    public void ativar() {
        this.status = Status.ATIVO;
    }

    public void inativar() {
        this.status = Status.INATIVO;
    }

    public String getNome() {
        return nome;
    }

    public Status getStatus() {
        return status;
    }

    public List<Jogo> getJogos() {
        return List.copyOf(jogos);
    }

    private static String validarTextoObrigatorio(
            String texto,
            String mensagem) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException(mensagem);
        }
        return texto.trim();
    }
}
