package com.bcopstein.ex4_lancheriaddd_v1.Aplicacao;

import org.springframework.stereotype.Component;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.DescontoService;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.List;

@Component
public class ListarPoliticasDescontoUC {
    private DescontoService descontoService;

    @Autowired
    public ListarPoliticasDescontoUC(DescontoService descontoService){
        this.descontoService = descontoService;
    }

    public List<String> run(){
        return descontoService.getCodigosDesconto();
    }
}
