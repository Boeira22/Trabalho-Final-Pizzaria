package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Impostos;

import org.springframework.stereotype.Component;

@Component
public class ImpostoUnico implements PoliticaImpostos{
    
    public String getCodigo(){
        return "Lei-2017";
    }

    @Override
    public double calcular(double valor){
        return valor * 0.1;
    }

}
    
