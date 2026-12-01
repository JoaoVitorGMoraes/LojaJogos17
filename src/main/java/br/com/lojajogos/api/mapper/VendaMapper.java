package br.com.lojajogos.api.mapper;

import br.com.lojajogos.api.dto.ItemVendaResponse;
import br.com.lojajogos.api.dto.VendaResponse;
import br.com.lojajogos.api.dto.VendaResumoResponse;
import br.com.lojajogos.domain.ItemVenda;
import br.com.lojajogos.domain.Venda;
import org.springframework.stereotype.Component;

@Component
public class VendaMapper {

    public VendaResponse toResponse(Venda venda) {
        return new VendaResponse(
                venda.getId(),
                venda.getCliente().getId(),
                venda.getCliente().getPessoa().getNome(),
                venda.getVendedor().getId(),
                venda.getVendedor().getPessoa().getNome(),
                venda.getDataVenda(),
                venda.getStatus(),
                venda.getItens().stream().map(this::toItemResponse).toList(),
                venda.calcularTotal());
    }

    public VendaResumoResponse toResumo(Venda venda) {
        return new VendaResumoResponse(
                venda.getId(),
                venda.getCliente().getId(),
                venda.getCliente().getPessoa().getNome(),
                venda.getVendedor().getId(),
                venda.getVendedor().getPessoa().getNome(),
                venda.getDataVenda(),
                venda.getStatus());
    }

    private ItemVendaResponse toItemResponse(ItemVenda item) {
        return new ItemVendaResponse(
                item.getId(),
                item.getJogo().getId(),
                item.getJogo().getNome(),
                item.getQuantidade(),
                item.getValorUnitario(),
                item.calcularSubtotal());
    }
}
