package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Descontos;

import org.springframework.stereotype.Component;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.PedidosRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.ItemPedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;
import java.util.List;
import java.time.LocalDateTime;

@Component 
public class ClienteFiel implements PoliticaDescontos{
    private PedidosRepository pedidosRepository;

    public ClienteFiel(PedidosRepository pedidosRepository) {
        this.pedidosRepository = pedidosRepository;
    }

    //cliente q faz 4 pedidos ou mais nos ultimos 20 dias recebe 7% de desconto
    @Override
    public double calcular(Cliente cliente, List<ItemPedido> itens) {
        int numPedidos = pedidosRepository.countPedidosByCliente(cliente.getCpf(), LocalDateTime.now().minusDays(20));
        int diasDesdeUltimoPedido = 0; 
        if (numPedidos >= 4) {
            return 0.07; //7% 
        }
        return 0.0; //0%
    }

    public String getCodigo(){
        return "ClienteFiel";
    }
} 
