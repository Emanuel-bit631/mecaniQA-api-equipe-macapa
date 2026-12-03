package br.com.mecaniQA.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MappedSuperclass;

// Base da entidade associativa Peça x OS/Pedido. Cada tabela de itens tem a
// sua entidade: ItemOrdemServico (ordem_servico_itens) e ItemPedidoPecas
// (pedido_pecas_itens).
@MappedSuperclass
public abstract class ItemPedido {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "peca_id", nullable = false)
    private Peca peca;

    @Column(name = "quantidade", nullable = false)
    private Integer quantidade;

    @Column(name = "preco_unitario", nullable = false,
            columnDefinition = "DECIMAL(12,2)")
    private Double precoUnitario;

    protected ItemPedido(){

    }

    protected ItemPedido(Peca peca, Integer quantidade, Double precoUnitario){
        this.peca = peca;
        this.quantidade = quantidade;
        this.precoUnitario = precoUnitario;
    }

    public Long getId(){
        return id;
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