package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JPA;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

// Uma linha do histórico de status do pedido (tabela pedido_historico)
@Embeddable
public class MudancaStatusJPA {
    @Column(name = "status")
    private String status;

    @Column(name = "data_hora")
    private LocalDateTime dataHora;

    protected MudancaStatusJPA() {}

    public MudancaStatusJPA(String status, LocalDateTime dataHora) {
        this.status = status;
        this.dataHora = dataHora;
    }

    public String getStatus() { return status; }
    public LocalDateTime getDataHora() { return dataHora; }
}
