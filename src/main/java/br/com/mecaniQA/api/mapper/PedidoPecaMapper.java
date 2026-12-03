package br.com.mecaniQA.api.mapper;

import org.springframework.stereotype.Component;

import br.com.mecaniQA.api.dto.ItemPedidoDTO;
import br.com.mecaniQA.api.dto.PedidoPecaResponseDTO;
import br.com.mecaniQA.api.model.ItemPedido;
import br.com.mecaniQA.api.model.PedidoPecas;

import java.util.ArrayList;
import java.util.List;

@Component
public class PedidoPecaMapper {

    public PedidoPecaResponseDTO toDTO(PedidoPecas entity) {
        if (entity == null) {
            return null;
        }

        List<ItemPedidoDTO> itensDTO = new ArrayList<>();
        if (entity.getItens() != null) {
            for (ItemPedido item : entity.getItens()) {
                Long pecaId = item.getPeca() != null ? item.getPeca().getId() : null;
                itensDTO.add(new ItemPedidoDTO(pecaId, item.getQuantidade(), item.getPrecoUnitario(), item.getSubtotal()));
            }
        }

        return new PedidoPecaResponseDTO(
                entity.getId(),
                entity.getDataPedido(),
                entity.getStatus(),
                itensDTO,
                entity.getValorTotal()
        );
    }
}
