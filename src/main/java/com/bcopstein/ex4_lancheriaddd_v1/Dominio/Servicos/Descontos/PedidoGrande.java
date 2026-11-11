package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Descontos;

import org.springframework.stereotype.Component;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.ItemPedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;

@Component
public class PedidoGrande implements PoliticaDescontos {

    public double calcular(Cliente cliente, java.util.List<ItemPedido> itens) {
        int qntd = itens.stream().mapToInt(ItemPedido::getQuantidade).sum();
        if (qntd >= 10) {
            return 0.05; //5% de desconto
        }
        return 0.0; //0% de desconto
    }

    public String getCodigo() {
        return "PedidoGrande";
    }

}
