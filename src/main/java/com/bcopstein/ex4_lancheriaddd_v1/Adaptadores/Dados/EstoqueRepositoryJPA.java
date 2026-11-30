package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JPA.ItemEstoqueJPA;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JPA.ItemEstoqueJpaRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.EstoqueRepository;

@Repository
public class EstoqueRepositoryJPA implements EstoqueRepository {
    private final ItemEstoqueJpaRepository itemEstoqueJpa;

    public EstoqueRepositoryJPA(ItemEstoqueJpaRepository itemEstoqueJpa) {
        this.itemEstoqueJpa = itemEstoqueJpa;
    }

    @Override
    @Transactional(readOnly = true)
    public int quantidadeDisponivel(long ingredienteId) {
        // sem linha no estoque = 0 porções
        return itemEstoqueJpa.findByIngredienteId(ingredienteId).map(ItemEstoqueJPA::getQuantidade).orElse(0);
    }

    @Override
    @Transactional
    public void atualizaQuantidade(long ingredienteId, int novaQuantidade) {
        itemEstoqueJpa.findByIngredienteId(ingredienteId).ifPresent(item -> item.setQuantidade(novaQuantidade));
    }
}
