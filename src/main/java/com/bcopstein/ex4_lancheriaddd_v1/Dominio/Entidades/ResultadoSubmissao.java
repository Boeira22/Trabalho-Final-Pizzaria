package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades;
import java.util.List;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.ItemPedido;

public record ResultadoSubmissao(Pedido pedido, List<ItemPedido> itensIndisponiveis){
    public boolean aprovado() {
        return itensIndisponiveis().isEmpty();
    }


    
}
