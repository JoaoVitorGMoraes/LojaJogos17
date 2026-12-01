
package br.com.lojajogos.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Objects;

@Entity
@Table(
        name = "jogo",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_jogo_codigo",
                columnNames = "codigo"))
public class Jogo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo", nullable = false, length = 50)
    private final String codigo;

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(nullable = false, length = 500)
    private String descricao;

    @Column(name = "saldo_estoque", nullable = false, precision = 18, scale = 3)
    private BigDecimal saldoEstoque;

    @Column(name = "valor_unitario", nullable = false, precision = 18, scale = 2)
    private BigDecimal valorUnitario;

    @Column(name = "estoque_minimo", nullable = false, precision = 18, scale = 3)
    private BigDecimal estoqueMinimo;

    @Column(name = "data_cadastro", nullable = false)
    private final LocalDate dataCadastro;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "categoria_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_jogo_categoria"))
    private Categoria categoria;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "desenvolvedora_id",
            foreignKey = @ForeignKey(name = "fk_jogo_desenvolvedora"))
    private Desenvolvedora desenvolvedora;

    public Jogo(
            String codigo,
            String nome,
            String descricao,
            BigDecimal saldoEstoque,
            BigDecimal valorUnitario,
            BigDecimal estoqueMinimo,
            LocalDate dataCadastro) {

        this.codigo = validarTextoObrigatorio(
                codigo,
                "Código é obrigatório");

        this.nome = validarTextoObrigatorio(
                nome,
                "Nome é obrigatório");

        this.descricao = validarTextoObrigatorio(
                descricao,
                "Descrição é obrigatória");

        this.saldoEstoque = validarNaoNegativo(
                saldoEstoque,
                "Saldo de estoque não pode ser negativo");

        this.valorUnitario = validarNaoNegativo(
                valorUnitario,
                "Valor unitário não pode ser negativo");

        this.estoqueMinimo = validarNaoNegativo(
                estoqueMinimo,
                "Estoque mínimo não pode ser negativo");

        this.dataCadastro = Objects.requireNonNull(
                dataCadastro,
                "Data de cadastro é obrigatória");

        this.status = Status.ATIVO;
    }

    public Jogo(
            String codigo,
            String nome,
            String descricao,
            BigDecimal saldoEstoque,
            BigDecimal valorUnitario,
            LocalDate dataCadastro) {

        this(
                codigo,
                nome,
                descricao,
                saldoEstoque,
                valorUnitario,
                BigDecimal.ZERO,
                dataCadastro);
    }

    protected Jogo() {
        this.codigo = null;
        this.dataCadastro = null;
    }

    public Long getId() {
        return id;
    }

    public BigDecimal calcularValorEstoque() {
        return saldoEstoque
                .multiply(valorUnitario)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public void receberEstoque(BigDecimal quantidade) {
        validarPositivo(
                quantidade,
                "Quantidade recebida deve ser maior que zero");

        this.saldoEstoque = saldoEstoque.add(quantidade);
    }

    public void retirarEstoque(BigDecimal quantidade) {
        validarPositivo(
                quantidade,
                "Quantidade retirada deve ser maior que zero");

        if (saldoEstoque.compareTo(quantidade) < 0) {
            throw new IllegalArgumentException(
                    "Saldo de estoque insuficiente");
        }

        this.saldoEstoque = saldoEstoque.subtract(quantidade);
    }

    public void alterarNome(String novoNome) {
        this.nome = validarTextoObrigatorio(
                novoNome,
                "Nome é obrigatório");
    }

    public void alterarDescricao(String novaDescricao) {
        this.descricao = validarTextoObrigatorio(
                novaDescricao,
                "Descrição é obrigatória");
    }

    public void alterarValorUnitario(BigDecimal novoValor) {
        this.valorUnitario = validarNaoNegativo(
                novoValor,
                "Valor unitário não pode ser negativo");
    }

    public void alterarEstoqueMinimo(BigDecimal novoEstoqueMinimo) {
        this.estoqueMinimo = validarNaoNegativo(
                novoEstoqueMinimo,
                "Estoque mínimo não pode ser negativo");
    }

    public void alterarCategoria(Categoria novaCategoria) {
        Objects.requireNonNull(
                novaCategoria,
                "Categoria é obrigatória");

        if (this.categoria == novaCategoria) {
            return;
        }

        novaCategoria.validarInclusao(this);

        if (this.categoria != null) {
            this.categoria.removerInternamente(this);
        }

        this.categoria = novaCategoria;
        novaCategoria.adicionarInternamente(this);
    }

    public void alterarDesenvolvedora(Desenvolvedora desenvolvedora) {
        this.desenvolvedora = desenvolvedora;
    }

    public void ativar() {
        this.status = Status.ATIVO;
    }

    public void inativar() {
        this.status = Status.INATIVO;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public BigDecimal getSaldoEstoque() {
        return saldoEstoque;
    }

    public BigDecimal getValorUnitario() {
        return valorUnitario;
    }

    public BigDecimal getEstoqueMinimo() {
        return estoqueMinimo;
    }

    public LocalDate getDataCadastro() {
        return dataCadastro;
    }

    public Status getStatus() {
        return status;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public Desenvolvedora getDesenvolvedora() {
        return desenvolvedora;
    }

    private static String validarTextoObrigatorio(
            String texto,
            String mensagem) {

        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException(mensagem);
        }

        return texto.trim();
    }

    private static BigDecimal validarNaoNegativo(
            BigDecimal valor,
            String mensagem) {

        Objects.requireNonNull(valor, mensagem);

        if (valor.signum() < 0) {
            throw new IllegalArgumentException(mensagem);
        }

        return valor;
    }

    private static void validarPositivo(
            BigDecimal valor,
            String mensagem) {

        Objects.requireNonNull(valor, mensagem);

        if (valor.signum() <= 0) {
            throw new IllegalArgumentException(mensagem);
        }
    }
}
