package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JPA;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "produtos")
public class ProdutoJPA {
    @Id
    @Column(name = "id")
    private Long id;

    @Column(name = "descricao")
    private String descricao;

    @Column(name = "preco")
    private Integer preco; // em centavos

    // produto_receita é uma tabela de ligação; cada produto tem uma receita
    @ManyToOne
    @JoinTable(name = "produto_receita",
        joinColumns = @JoinColumn(name = "produto_id"),
        inverseJoinColumns = @JoinColumn(name = "receita_id"))
    private ReceitaJPA receita;

    protected ProdutoJPA() {}

    public Long getId() { return id; }
    public String getDescricao() { return descricao; }
    public Integer getPreco() { return preco; }
    public ReceitaJPA getReceita() { return receita; }
}
