package br.com.mecaniQA.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

// Entidade associativa Peça x OS/Pedido: embutida porque é gravada em duas
// tabelas (ordem_servico_itens e pedido_pecas_itens) com a mesma estrutura.
@Embeddable
public class ItemPedido {
    @ManyToOne(optional = false)
    @JoinColumn(name = "peca_id", nullable = false)
    private Peca peca;

    @Column(name = "quantidade", nullable = false)
    private Integer quantidade;

    @Column(name = "preco_unitario", nullable = false,
            columnDefinition = "DECIMAL(12,2)")
    private Double precoUnitario;

    public ItemPedido(){

    }

    public ItemPedido(Peca peca, Integer quantidade, Double precoUnitario){
        this.peca = peca;
        this.quantidade = quantidade;
        this.precoUnitario = precoUnitario;
    }

    public Peca getPeca(){
        return peca;
    }

    public void setPeca(Peca peca){
        this.peca = peca;
    }

    public Integer getQuantidade(){
        return quantidade;
    }

    public void setQuantidade(Integer quantidade){
        this.quantidade = quantidade;
    }

    public Double getPrecoUnitario(){
        return precoUnitario;
    }

    public void setPrecoUnitario(Double precoUnitario){
        this.precoUnitario = precoUnitario;
    }

    public Double getSubtotal() {
        if(precoUnitario != null && quantidade != null){
            return precoUnitario * quantidade;
        }
        return 0.0;
    }
}