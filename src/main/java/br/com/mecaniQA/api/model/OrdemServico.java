package br.com.mecaniQA.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.CascadeType;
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

    @OneToMany(mappedBy = "ordemServico",
            cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemOrdemServico> itensPeca;

    public OrdemServico(){
        this.status = StatusOrdemServico.ABERTO;
        this.servicos = new ArrayList<>();
        this.itensPeca = new ArrayList<>();
    }

    public OrdemServico(Long id, String cliente, String veiculo, StatusOrdemServico status, List<Servico> servicos , List<ItemOrdemServico> itensPeca){
        this.id = id;
        this.cliente = cliente;
        this.veiculo = veiculo;
        this.status = status != null? status : StatusOrdemServico.ABERTO;
        this.servicos = servicos != null? servicos: new ArrayList<>();
        this.itensPeca = new ArrayList<>();
        setItensPeca(itensPeca);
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

    public List<ItemOrdemServico> getItensPeca(){
        return itensPeca;
    }

    // Substitui o conteúdo (sem trocar a lista) para o orphanRemoval apagar os itens antigos.
    public void setItensPeca(List<ItemOrdemServico> novosItens){
        this.itensPeca.clear();
        if (novosItens != null) {
            for (ItemOrdemServico item : novosItens) {
                adicionarItemPeca(item);
            }
        }
    }

    public void adicionarItemPeca(ItemOrdemServico item){
        item.setOrdemServico(this);
        this.itensPeca.add(item);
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