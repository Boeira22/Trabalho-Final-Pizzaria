package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados;
import java.time.LocalDateTime;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido.Status;

public interface PedidosRepository {
    public int countPedidosByCliente(String clienteCpf, LocalDateTime desde);

    public long salvar(Pedido pedido); //vai salvar um id 

    public long buscarPorId(long id);

    public status atualizar(Pedido pedido);
}
