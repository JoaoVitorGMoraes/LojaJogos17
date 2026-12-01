
package br.com.lojajogos.api.mapper;

import br.com.lojajogos.domain.Desenvolvedora;
import br.com.lojajogos.domain.Jogo;
import br.com.lojajogos.api.dto.JogoRequest;
import br.com.lojajogos.api.dto.JogoResponse;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class JogoMapper {

    public Jogo toEntity(JogoRequest request) {
        return new Jogo(
                request.codigo(),
                request.nome(),
                request.descricao() == null || request.descricao().isBlank()
                        ? "Sem descrição"
                        : request.descricao(),
                request.saldoEstoque(),
                request.valorUnitario(),
                request.estoqueMinimo(),
                LocalDate.now()
        );
    }

    public JogoResponse toResponse(Jogo jogo) {
        Desenvolvedora desenvolvedora = jogo.getDesenvolvedora();

        return new JogoResponse(
                jogo.getId(),
                jogo.getCodigo(),
                jogo.getNome(),
                jogo.getDescricao(),
                jogo.getSaldoEstoque(),
                jogo.getValorUnitario(),
                jogo.getEstoqueMinimo(),
                jogo.calcularValorEstoque(),
                jogo.getDataCadastro(),
                jogo.getStatus(),
                jogo.getCategoria().getId(),
                jogo.getCategoria().getNome(),
                desenvolvedora == null ? null : desenvolvedora.getId(),
                desenvolvedora == null ? null : desenvolvedora.getNome()
        );
    }
}
