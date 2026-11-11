package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao.Presenters.CabecalhoCardapioPresenter;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.RecuperaListaCardapiosUC;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.DefinirCardapioCorrenteUC;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.DefinirDescontoCorrenteUC;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.ListarPoliticasDescontoUC;

@RestController
@RequestMapping("/adm")
public class AdmController{
    private RecuperaListaCardapiosUC recuperaListaCardapioUC;
    private DefinirCardapioCorrenteUC definirCardapioCorrenteUC;
    private ListarPoliticasDescontoUC listarPoliticasDescontoUC;
    private DefinirDescontoCorrenteUC definirDescontoCorrenteUC;

    public AdmController(RecuperaListaCardapiosUC recuperaListaCardapioUC, DefinirCardapioCorrenteUC definirCardapioCorrenteUC, ListarPoliticasDescontoUC listarPoliticasDescontoUC, DefinirDescontoCorrenteUC definirDescontoCorrenteUC){
        this.recuperaListaCardapioUC = recuperaListaCardapioUC;
        this.definirCardapioCorrenteUC = definirCardapioCorrenteUC;
        this.listarPoliticasDescontoUC = listarPoliticasDescontoUC;
        this.definirDescontoCorrenteUC = definirDescontoCorrenteUC;
    } 

    @GetMapping("/cardapios")
    @CrossOrigin("*")
    public List<CabecalhoCardapioPresenter> recuperaListaCardapios(){
         List<CabecalhoCardapioPresenter> lstCardapios = 
            recuperaListaCardapioUC.run().cabecalhos().stream()
            .map(cabCar -> new CabecalhoCardapioPresenter(cabCar.id(),cabCar.titulo()))
            .toList();
         return lstCardapios;
    }

    @PutMapping("/cardapios/{id}/corrente")
    @CrossOrigin("*")
    public ResponseEntity<Void> defineCardapioCorrente(@PathVariable(value="id") long id){
    boolean ok = definirCardapioCorrenteUC.run(id);
    return ok ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }

    @GetMapping("/descontos")
    @CrossOrigin("*")
    public List<String> listaPoliticaDescontos(){
       return listarPoliticasDescontoUC.run();
    }


    @PutMapping("/descontos/{codigo}/corrente")
    @CrossOrigin("*")
    public ResponseEntity<Void> defineDescontoCorrente(@PathVariable(value="codigo") String codigo){
        boolean ok = definirDescontoCorrenteUC.run(codigo);
        return ok ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }

}
