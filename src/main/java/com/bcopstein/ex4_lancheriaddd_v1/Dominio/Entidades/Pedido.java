package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Pedido {
    public enum Status {
        NOVO,
        APROVADO,
        PAGO,
        AGUARDANDO,
        PREPARACAO,
        PRONTO,
        TRANSPORTE,
        ENTREGUE,
        CANCELADO
    }
    private long id;
    private Cliente cliente;
    private LocalDateTime dataHoraPagamento;
    private List<ItemPedido> itens;
    private Status status;
    private double valor;
    private double impostos;
    private double desconto;
    private double valorCobrado;
    private List<MudancaStatus> historicoStatus;

    public Pedido(Cliente cliente, LocalDateTime dataHoraPagamento, List<ItemPedido> itens, double valor,
         double impostos, double desconto, double valorCobrado) {
        this.cliente = cliente;
        this.dataHoraPagamento = dataHoraPagamento;
        this.itens = itens;
        this.status = Status.NOVO;
        this.valor = valor;
        this.impostos = impostos;
        this.desconto = desconto;
        this.valorCobrado = valorCobrado;
        this.historicoStatus = new ArrayList<>();
        this.historicoStatus.add(new MudancaStatus(this.status, LocalDateTime.now()));
    }

    // Reconstrói um pedido já persistido (usado pela camada de dados ao ler do banco)
    public Pedido(long id, Cliente cliente, LocalDateTime dataHora, List<ItemPedido> itens, double valor,
            double impostos, double desconto, double valorCobrado, Status status, List<MudancaStatus> historico) {
        this.id = id;
        this.cliente = cliente;
        this.dataHoraPagamento = dataHora;
        this.itens = itens;
        this.valor = valor;
        this.impostos = impostos;
        this.desconto = desconto;
        this.valorCobrado = valorCobrado;
        this.status = status;
        this.historicoStatus = new ArrayList<>(historico);
    }

    public long getId() {
        return id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public LocalDateTime getDataHoraPagamento() {
        return dataHoraPagamento;
    }

    public List<ItemPedido> getItens() {
        return itens;
    }

    public Status getStatus() {
        return status;
    }

    public double getValor() {
        return valor;
    }

    public double getImpostos() {
        return impostos;
    }

    public double getDesconto() {
        return desconto;
    }

    public double getValorCobrado() {
        return valorCobrado;
    }

    public Status mudaStatus(Status novoStatus){
        this.status = novoStatus;
        this.historicoStatus.add(new MudancaStatus(this.status, LocalDateTime.now()));
        return this.status;
    }

    public List<MudancaStatus> getHistorico() {
        return List.copyOf(historicoStatus); // Retorna uma cópia imutável da lista de histórico
    }

    public void atribuiId(long id) {
        if(this.id != 0){
            throw new IllegalStateException("ID já foi atribuído"); 
        } 
        if(id <= 0){
            throw new IllegalArgumentException("ID não pode ser menor ou igual a zero"); 
        } this.id = id;
    }
}
