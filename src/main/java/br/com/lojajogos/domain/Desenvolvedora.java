
package br.com.lojajogos.domain;

import jakarta.persistence.*;

@Entity
@Table(
        name = "desenvolvedora",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_desenvolvedora_cnpj",
                columnNames = "cnpj"))
public class Desenvolvedora {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nome", nullable = false, length = 150)
    private String nome;

    @Column(nullable = false, length = 14)
    private String cnpj;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status;

    protected Desenvolvedora() {
    }

    public Desenvolvedora(String nome, String cnpj) {
        this.nome = validarTextoObrigatorio(nome);
        this.cnpj = validarCnpj(cnpj);
        this.status = Status.ATIVO;
    }

    public void alterarNome(String novoNome) {
        this.nome = validarTextoObrigatorio(novoNome);
    }

    public void alterarCnpj(String novoCnpj) {
        this.cnpj = validarCnpj(novoCnpj);
    }

    public void ativar() {
        this.status = Status.ATIVO;
    }

    public void inativar() {
        this.status = Status.INATIVO;
    }

    private String validarTextoObrigatorio(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("Texto obrigatório");
        }
        return texto.trim();
    }

    private String validarCnpj(String cnpj) {
        if (cnpj == null || !cnpj.matches("\\d{14}")) {
            throw new IllegalArgumentException(
                    "CNPJ deve possuir 14 dígitos");
        }
        return cnpj;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getCnpj() {
        return cnpj;
    }

    public Status getStatus() {
        return status;
    }
}
