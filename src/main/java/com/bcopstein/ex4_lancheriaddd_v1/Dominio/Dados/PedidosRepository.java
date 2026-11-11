package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados;
import java.time.LocalDateTime;

public interface PedidosRepository {
    public int countPedidosByCliente(String clienteCpf, LocalDateTime desde);
}
