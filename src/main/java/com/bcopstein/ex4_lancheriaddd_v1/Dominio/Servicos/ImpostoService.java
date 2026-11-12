package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;

import org.springframework.stereotype.Service;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Impostos.PoliticaImpostos;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;

@Service
public class ImpostoService {
    private List<PoliticaImpostos> politicas;
    private String codigoImposto; 

    public ImpostoService(List<PoliticaImpostos> politicas, @Value("${LEI_IMPOSTO:Lei-2017}") String codigoImposto) { //${ ... } significa "lê a configuração com este nome"
        this.politicas = politicas;
        this.codigoImposto = codigoImposto;
        boolean existe = politicas.stream().anyMatch(p -> p.getCodigo().equals(codigoImposto));
        if(!existe){
            throw new IllegalArgumentException(codigoImposto + " não encontrada. Disponíveis: " + getCodigosImposto());
        }
    }

    public double calcularImposto(double valor){ 
       for(int i = 0; i < politicas.size(); i++){
            if(politicas.get(i).getCodigo().equals(codigoImposto)){
                return politicas.get(i).calcular(valor);
            }
        }
        return 0.0; 
    }

    public List<String> getCodigosImposto(){ 
        return politicas.stream().map(PoliticaImpostos::getCodigo).toList();
    }

}
