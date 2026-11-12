package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Impostos;

import org.springframework.stereotype.Component;

@Component
public class ImpostoGradual implements PoliticaImpostos{
    public String getCodigo(){
        return "Lei-1903";
    }

    @Override
    public double calcular(double valor){
        if(valor <= 200){
            return valor * 0.05;
        }else if(valor <= 500 ){
            return valor * 0.1;
        }else{
            return valor * 0.15;
        }
    }
}
    

