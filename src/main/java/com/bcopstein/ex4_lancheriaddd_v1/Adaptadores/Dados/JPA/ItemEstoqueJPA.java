package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JPA;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "itensEstoque")
public class ItemEstoqueJPA {
    @Id
    @Column(name = "id")
    private Long id;

    @Column(name = "quantidade")
    private Integer quantidade; // em porções

    @Column(name = "ingrediente_id")
    private Long ingredienteId;

    protected ItemEstoqueJPA() {}

    public Long getId() { return id; }
    public Integer getQuantidade() { return quantidade; }
    public void setQuantidade(Integer quantidade) { this.quantidade = quantidade; }
    public Long getIngredienteId() { return ingredienteId; }
}
