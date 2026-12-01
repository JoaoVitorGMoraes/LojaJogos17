package br.com.lojajogos.api.dto;

import br.com.lojajogos.domain.Status;

import java.math.BigDecimal;
import java.time.LocalDate;

public record JogoResponse(
    Long id,
    String codigo,
    String nome,
    String descricao,
    BigDecimal saldoEstoque,
    BigDecimal valorUnitario,
    BigDecimal estoqueMinimo,
    BigDecimal valorEstoque,
    LocalDate dataCadastro,
    Status status,
    Long categoriaId,
    String categoriaNome,
    Long desenvolvedoraId,
    String desenvolvedoraNome
) {
}
