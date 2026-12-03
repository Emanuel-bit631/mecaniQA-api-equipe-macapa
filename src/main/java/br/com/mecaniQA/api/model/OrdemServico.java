package br.com.mecaniQA.api.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ordens_servico")
public class OrdemServico {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cliente", nullable = false, length = 150)
    private String cliente;

    @Column(name = "veiculo", nullable = false, length = 150)
    private String veiculo;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 40)
    private StatusOrdemServico status;

    @ManyToMany
    @JoinTable(
            name = "ordem_servico_servicos",
            joinColumns = @JoinColumn(name = "ordem_servico_id"),
            inverseJoinColumns = @JoinColumn(name = "servico_id")
    )
    private List<Servico> servicos;

    @ElementCollection
    @CollectionTable(
            name = "ordem_servico_itens",
            joinColumns = @JoinColumn(name = "ordem_servico_id")
    )
    private List<ItemPedido> itensPeca;

    public OrdemServico(){
        this.status = StatusOrdemServico.ABERTO;
        this.servicos = new ArrayList<>();
        this.itensPeca = new ArrayList<>();
    }

    public OrdemServico(Long id, String cliente, String veiculo, StatusOrdemServico status, List<Servico> servicos , List<ItemPedido> itensPeca){
        this.id = id;
        this.cliente = cliente;
        this.veiculo = veiculo;
        this.status = status != null? status : StatusOrdemServico.ABERTO;
        this.servicos = servicos != null? servicos: new ArrayList<>();
        this.itensPeca = itensPeca != null? itensPeca: new ArrayList<>();
    }

    public Long getId(){
        return id;
    }

    public void setId(Long id){
        this.id = id;
    }

    public String getCliente(){
        return cliente;
    }

    public void setCliente(String cliente){
        this.cliente = cliente;
    }

    public String getVeiculo(){
        return veiculo;
    }

    public void setVeiculo(String veiculo){
        this.veiculo = veiculo;
    }

    public StatusOrdemServico getStatus(){
        return status;
    }

    public void setStatus(StatusOrdemServico status){
        this.status = status;
    }

    public List<Servico> getServicos(){
        return servicos;
    }

    public void setServicos(List<Servico> servicos){
        this.servicos = servicos;
    }

    public List<ItemPedido> getItensPeca(){
        return itensPeca;
    }

    public void setItensPeca(List<ItemPedido> itensPeca){
        this.itensPeca = itensPeca;
    }

    public Double getValorTotal(){
        double total = 0.0;
        if(servicos != null){
            for (Servico s : servicos){
                if(s.getCustoTabelado() != null){
                    total += s.getCustoTabelado();
                }
            }
        }
        if(itensPeca != null){
            for(ItemPedido item : itensPeca){
                total += item.getSubtotal();
              }
            }
           return total;
        }
      }