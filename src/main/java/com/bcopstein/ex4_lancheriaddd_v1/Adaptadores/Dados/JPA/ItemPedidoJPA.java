package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JPA;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "itens_pedido")
public class ItemPedidoJPA {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "produto_id")
    private ProdutoJPA produto;

    @Column(name = "quantidade")
    private Integer quantidade;

    protected ItemPedidoJPA() {}

    public ItemPedidoJPA(ProdutoJPA produto, Integer quantidade) {
        this.produto = produto;
        this.quantidade = quantidade;
    }

    public Long getId() { return id; }
    public ProdutoJPA getProduto() { return produto; }
    public Integer getQuantidade() { return quantidade; }
}
