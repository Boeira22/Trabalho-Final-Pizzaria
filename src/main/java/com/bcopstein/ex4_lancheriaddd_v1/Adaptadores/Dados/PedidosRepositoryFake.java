package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.PedidosRepository;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;
import java.util.HashMap;

@Component
public class PedidosRepositoryFake implements PedidosRepository {
    private long Ids= 1;
    private HashMap<Long, Pedido> pedidos = new HashMap<>();

    @Override
    public int countPedidosByCliente(String clienteCpf, LocalDateTime desde) {
        return 5;
    }

    @Override
    public Pedido salvar(Pedido pedido) {
        pedido.atribuiId(Ids);
        pedidos.put(Ids, pedido);
        Ids++;
        return pedido;
    }

    @Override
    public Pedido buscarPorId(long id) {
        return pedidos.get(id);
    }

    @Override
    public void atualizar(Pedido pedido) {
        pedidos.put(pedido.getId(), pedido);
    }

    
    
}
    