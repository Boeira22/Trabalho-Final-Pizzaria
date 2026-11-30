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
@Table(name = "receitas")
public class ReceitaJPA {
    @Id
    @Column(name = "id")
    private Long id;

    @Column(name = "titulo")
    private String titulo;

    @ManyToMany
    @JoinTable(name = "receita_ingrediente",
        joinColumns = @JoinColumn(name = "receita_id"),
        inverseJoinColumns = @JoinColumn(name = "ingrediente_id"))
    private List<IngredienteJPA> ingredientes;

    protected ReceitaJPA() {}

    public Long getId() { return id; }
    public String getTitulo() { return titulo; }
    public List<IngredienteJPA> getIngredientes() { return ingredientes; }
}
