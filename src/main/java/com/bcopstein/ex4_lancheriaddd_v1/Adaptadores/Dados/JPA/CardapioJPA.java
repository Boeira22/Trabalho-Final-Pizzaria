package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JPA;

import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "cardapios")
public class CardapioJPA {
    @Id
    @Column(name = "id")
    private Long id;

    @Column(name = "titulo")
    private String titulo;

    @Column(name = "corrente")
    private boolean corrente;

    @ManyToMany
    @JoinTable(name = "cardapio_produto",
        joinColumns = @JoinColumn(name = "cardapio_id"),
        inverseJoinColumns = @JoinColumn(name = "produto_id"))
    private List<ProdutoJPA> produtos;

    protected CardapioJPA() {}

    public Long getId() { return id; }
    public String getTitulo() { return titulo; }
    public boolean isCorrente() { return corrente; }
    public void setCorrente(boolean corrente) { this.corrente = corrente; }
    public List<ProdutoJPA> getProdutos() { return produtos; }
}
