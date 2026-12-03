
package br.com.mecaniQA.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Table;

import java.util.List;
import java.time.LocalDateTime;
import java.util.ArrayList;

@Entity
@Table(name = "pedidos_pecas")
public class PedidoPecas {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ordem_servico_id", nullable = false)
    private OrdemServico ordemServico;

    @Column(name = "data_pedido", nullable = false)
    private LocalDateTime dataPedido;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 40)
    private StatusPedido status;

    @OneToMany(mappedBy = "pedido",
            cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemPedidoPecas> itens;

    public PedidoPecas(){
        this.dataPedido = LocalDateTime.now();
        this.status = StatusPedido.ORCANDO;
        this.itens = new ArrayList<>();
    }

    public PedidoPecas(Long id, LocalDateTime dataPedido, StatusPedido status, List<ItemPedidoPecas> itens){
        this.id = id;
        this.dataPedido = dataPedido != null? dataPedido: LocalDateTime.now();
        this.status = status != null? status: StatusPedido.ORCANDO;
        this.itens = new ArrayList<>();
        setItens(itens);
    }

    public Long getId(){
        return id;
    }

    public void setId(Long id){
        this.id = id;
    }

    public OrdemServico getOrdemServico(){
        return ordemServico;
    }

    public void setOrdemServico(OrdemServico ordemServico){
        this.ordemServico = ordemServico;
    }

    public LocalDateTime getDataPedido(){
        return dataPedido;
    }

    public void setDataPedido(LocalDateTime dataPedido){
        this.dataPedido = dataPedido;
    }

    public StatusPedido getStatus(){
        return status;
    }

    public void setStatus(StatusPedido status){
        this.status = status;
    }

    public List<ItemPedidoPecas> getItens(){
        return itens;
    }

    // Substitui o conteúdo (sem trocar a lista) para o orphanRemoval apagar os itens antigos.
    public void setItens(List<ItemPedidoPecas> novosItens){
        this.itens.clear();
        if (novosItens != null) {
            adicionarItens(novosItens);
        }
    }

    public Double getValorTotal(){
        double total = 0.0;
        if(itens != null){
            for (ItemPedido item : itens){
                total += item.getSubtotal();
            }
        }
        return total;
    }

    public void adicionarItem(ItemPedidoPecas item) {
        if (item != null) {
            item.setPedido(this);
            this.itens.add(item);
        }
    }

    public void adicionarItens(List<ItemPedidoPecas> novosItens) {
        for (ItemPedidoPecas item : novosItens) {
            adicionarItem(item);
        }
    }
}
