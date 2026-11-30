package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados;

import java.util.List;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JPA.CardapioJpaRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JPA.MapeadorJPA;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JPA.ProdutoJpaRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.ProdutosRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Produto;

@Repository
@Transactional(readOnly = true)
public class ProdutosRepositoryJPA implements ProdutosRepository {
    private final ProdutoJpaRepository produtoJpa;
    private final CardapioJpaRepository cardapioJpa;

    public ProdutosRepositoryJPA(ProdutoJpaRepository produtoJpa, CardapioJpaRepository cardapioJpa) {
        this.produtoJpa = produtoJpa;
        this.cardapioJpa = cardapioJpa;
    }

    @Override
    public Produto recuperaProdutoPorid(long id) {
        return produtoJpa.findById(id).map(MapeadorJPA::produto).orElse(null);
    }

    @Override
    public List<Produto> recuperaProdutosCardapio(long id) {
        return cardapioJpa.findById(id)
            .map(c -> c.getProdutos().stream().map(MapeadorJPA::produto).toList())
            .orElse(List.of());
    }
}
