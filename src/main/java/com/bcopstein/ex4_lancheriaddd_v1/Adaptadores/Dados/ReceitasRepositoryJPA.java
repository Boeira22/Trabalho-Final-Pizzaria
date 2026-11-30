package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JPA.MapeadorJPA;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JPA.ReceitaJpaRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.ReceitasRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Receita;

@Repository
@Transactional(readOnly = true)
public class ReceitasRepositoryJPA implements ReceitasRepository {
    private final ReceitaJpaRepository receitaJpa;

    public ReceitasRepositoryJPA(ReceitaJpaRepository receitaJpa) {
        this.receitaJpa = receitaJpa;
    }

    @Override
    public Receita recuperaReceita(long id) {
        return receitaJpa.findById(id).map(MapeadorJPA::receita).orElse(null);
    }
}
