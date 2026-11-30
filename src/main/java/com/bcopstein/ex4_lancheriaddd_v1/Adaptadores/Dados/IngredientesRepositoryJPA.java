package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados;

import java.util.List;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JPA.IngredienteJpaRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JPA.MapeadorJPA;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JPA.ReceitaJpaRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.IngredientesRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Ingrediente;

@Repository
@Transactional(readOnly = true)
public class IngredientesRepositoryJPA implements IngredientesRepository {
    private final IngredienteJpaRepository ingredienteJpa;
    private final ReceitaJpaRepository receitaJpa;

    public IngredientesRepositoryJPA(IngredienteJpaRepository ingredienteJpa, ReceitaJpaRepository receitaJpa) {
        this.ingredienteJpa = ingredienteJpa;
        this.receitaJpa = receitaJpa;
    }

    @Override
    public List<Ingrediente> recuperaTodos() {
        return ingredienteJpa.findAll().stream().map(MapeadorJPA::ingrediente).toList();
    }

    @Override
    public List<Ingrediente> recuperaIngredientesReceita(long id) {
        return receitaJpa.findById(id)
            .map(r -> r.getIngredientes().stream().map(MapeadorJPA::ingrediente).toList())
            .orElse(List.of());
    }
}
