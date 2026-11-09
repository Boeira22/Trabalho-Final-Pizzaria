package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao;

import java.util.HashSet;
import java.util.Set;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao.Presenters.CardapioPresenter;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.CarregarCardapioCorrenteUC;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.RecuperarCardapioUC;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Responses.CardapioResponse;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Produto;

@RestController
@RequestMapping("/cardapio")
public class CardapioController {
    private RecuperarCardapioUC recuperaCardapioUC;
    private CarregarCardapioCorrenteUC carregarCardapioCorrenteUC;

    public CardapioController(RecuperarCardapioUC recuperaCardapioUC,
                              CarregarCardapioCorrenteUC carregarCardapioCorrenteUC) {
        this.recuperaCardapioUC = recuperaCardapioUC;
        this.carregarCardapioCorrenteUC = carregarCardapioCorrenteUC;
    }

    @GetMapping("/corrente")
    @CrossOrigin("*")
    public ResponseEntity<CardapioPresenter> carregaCardapioCorrente(){
        CardapioResponse cardapioResponse = carregarCardapioCorrenteUC.run();
        if (cardapioResponse == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(montaPresenter(cardapioResponse));
    }

    @GetMapping("/{id}")
    @CrossOrigin("*")
    public CardapioPresenter recuperaCardapio(@PathVariable(value="id")long id){
        return montaPresenter(recuperaCardapioUC.run(id));
    }

    private CardapioPresenter montaPresenter(CardapioResponse cardapioResponse){
        Set<Long> conjIdSugestoes = new HashSet<>(cardapioResponse.getSugestoesDoChef().stream()
            .map(produto->produto.getId())
            .toList());
        CardapioPresenter cardapioPresenter = new CardapioPresenter(cardapioResponse.getCardapio().getCabecalhoCardapio().titulo());
        for(Produto produto:cardapioResponse.getCardapio().getProdutos()){
            boolean sugestao = conjIdSugestoes.contains(produto.getId());
            cardapioPresenter.insereItem(produto.getId(), produto.getDescricao(), produto.getPreco(), sugestao);
        }
        return cardapioPresenter;
    }
}
