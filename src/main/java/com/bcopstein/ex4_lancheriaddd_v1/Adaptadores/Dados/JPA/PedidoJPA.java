package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JPA;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "pedidos")
public class PedidoJPA {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "cliente_cpf")
    private ClienteJPA cliente;

    @Column(name = "data_hora")
    private LocalDateTime dataHora;

    @Column(name = "status")
    private String status;

    @Column(name = "valor")
    private double valor;

    @Column(name = "impostos")
    private double impostos;

    @Column(name = "desconto")
    private double desconto;

    @Column(name = "valor_cobrado")
    private double valorCobrado;

    // os itens são salvos/removidos junto com o pedido
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "pedido_id", nullable = false)
    private List<ItemPedidoJPA> itens = new ArrayList<>();

    // histórico de status (status + data/hora), na ordem em que aconteceu
    @ElementCollection
    @CollectionTable(name = "pedido_historico", joinColumns = @JoinColumn(name = "pedido_id"))
    @OrderColumn(name = "ordem")
    private List<MudancaStatusJPA> historico = new ArrayList<>();

    protected PedidoJPA() {}

    public PedidoJPA(ClienteJPA cliente, LocalDateTime dataHora, String status, double valor, double impostos,
            double desconto, double valorCobrado, List<ItemPedidoJPA> itens, List<MudancaStatusJPA> historico) {
        this.cliente = cliente;
        this.dataHora = dataHora;
        this.status = status;
        this.valor = valor;
        this.impostos = impostos;
        this.desconto = desconto;
        this.valorCobrado = valorCobrado;
        this.itens.addAll(itens);
        this.historico.addAll(historico);
    }

    public Long getId() { return id; }
    public ClienteJPA getCliente() { return cliente; }
    public LocalDateTime getDataHora() { return dataHora; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public double getValor() { return valor; }
    public double getImpostos() { return impostos; }
    public double getDesconto() { return desconto; }
    public double getValorCobrado() { return valorCobrado; }
    public List<ItemPedidoJPA> getItens() { return itens; }
    public List<MudancaStatusJPA> getHistorico() { return historico; }
}
