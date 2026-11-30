package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados;

import java.util.List;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JPA.CardapioJPA;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JPA.CardapioJpaRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JPA.MapeadorJPA;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JPA.ProdutoJpaRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.CardapioRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.CabecalhoCardapio;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cardapio;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Produto;

@Repository
@Transactional(readOnly = true)
public class CardapioRepositoryJPA implements CardapioRepository {
    private final CardapioJpaRepository cardapioJpa;
    private final ProdutoJpaRepository produtoJpa;

    public CardapioRepositoryJPA(CardapioJpaRepository cardapioJpa, ProdutoJpaRepository produtoJpa) {
        this.cardapioJpa = cardapioJpa;
        this.produtoJpa = produtoJpa;
    }

    @Override
    public List<CabecalhoCardapio> cardapiosDisponiveis() {
        return cardapioJpa.findAll().stream()
            .map(c -> new CabecalhoCardapio(c.getId(), c.getTitulo()))
            .toList();
    }

    @Override
    public Cardapio recuperaPorId(long id) {
        return cardapioJpa.findById(id).map(this::paraDominio).orElse(null);
    }

    @Override
    // Por enquanto retorna sempre a pizza de queijo e presunto como indicação do "chef" (igual ao estudo de caso)
    public List<Produto> indicacoesDoChef() {
        return produtoJpa.findById(2L).map(p -> List.of(MapeadorJPA.produto(p))).orElse(List.of());
    }

    @Override
    @Transactional
    public void defineCorrente(long id) {
        // só um cardápio fica marcado como corrente; as entidades gerenciadas são gravadas ao fim da transação
        for (CardapioJPA c : cardapioJpa.findAll()) {
            c.setCorrente(c.getId() == id);
        }
    }

    @Override
    public Cardapio recuperaCorrente() {
        return cardapioJpa.findFirstByCorrenteTrue().map(this::paraDominio).orElse(null);
    }

    private Cardapio paraDominio(CardapioJPA c) {
        List<Produto> produtos = c.getProdutos().stream().map(MapeadorJPA::produto).toList();
        return new Cardapio(new CabecalhoCardapio(c.getId(), c.getTitulo()), produtos);
    }
}
