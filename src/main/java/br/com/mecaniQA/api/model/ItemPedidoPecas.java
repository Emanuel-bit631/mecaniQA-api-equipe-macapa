package br.com.mecaniQA.api.model;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "pedido_pecas_itens")
public class ItemPedidoPecas extends ItemPedido {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_id", nullable = false)
    private PedidoPecas pedido;

    public ItemPedidoPecas() {
    }

    public ItemPedidoPecas(Peca peca, Integer quantidade, Double precoUnitario) {
        super(peca, quantidade, precoUnitario);
    }

    public PedidoPecas getPedido() {
        return pedido;
    }

    public void setPedido(PedidoPecas pedido) {
        this.pedido = pedido;
    }
}
