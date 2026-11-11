package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;

import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Descontos.PoliticaDescontos;
import java.util.List;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.ItemPedido;

@Service  
public class DescontoService{
    private  List<PoliticaDescontos> politicas;
    private String codigoDesconto = "PromocaoVerao"; //default 

    public DescontoService(List<PoliticaDescontos> politicas) {
        this.politicas = politicas;
    }

    public List<String> getCodigosDesconto(){ //lista de codigos de desconto 
        return politicas.stream().map(PoliticaDescontos::getCodigo).toList();
    } 

    public boolean defineCorrente(String codigo){
        for(int i = 0; i < politicas.size(); i++){
            if(politicas.get(i).getCodigo().equals(codigo)){
                codigoDesconto = codigo;
                return true;
            }
        }
        return false;
    }

    public double calcularDesconto(Cliente cliente, List<ItemPedido> itens){
        for(int i = 0; i < politicas.size(); i++){
            if(politicas.get(i).getCodigo().equals(codigoDesconto)){
                return politicas.get(i).calcular(cliente, itens);
            }
        }
        return 0.0;
    }




}