package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Descontos;

import java.util.List;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.ItemPedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;

public interface PoliticaDescontos {
    //pega o cliente e a lista de intens pra calcular o desconto
    public double calcular(Cliente cliente, List<ItemPedido> itens); 
    public String getCodigo();

}
