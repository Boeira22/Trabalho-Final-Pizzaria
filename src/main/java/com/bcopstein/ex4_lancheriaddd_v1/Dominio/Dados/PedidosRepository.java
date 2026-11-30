package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados;
import java.time.LocalDateTime;
import java.util.List;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;

public interface PedidosRepository {
    public int countPedidosByCliente(String clienteCpf, LocalDateTime desde);

    public Pedido salvar(Pedido pedido); //vai salvar um id 

    public Pedido buscarPorId(long id);

    public void atualizar(Pedido pedido);

    // Todos os pedidos de um cliente (UC10)
    public List<Pedido> listarPorCliente(String cpf);
}
