package com.bcopstein.ex4_lancheriaddd_v1.Aplicacao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.DescontoService;

@Component
public class DefinirDescontoCorrenteUC {
    private DescontoService descontoService;

    @Autowired
    public DefinirDescontoCorrenteUC(DescontoService descontoService){
        this.descontoService = descontoService;
    }

    public boolean run(String codigo){
        return descontoService.defineCorrente(codigo);
    }
}
