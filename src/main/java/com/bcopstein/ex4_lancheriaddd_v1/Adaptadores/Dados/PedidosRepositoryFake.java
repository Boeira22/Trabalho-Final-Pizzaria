package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.PedidosRepository;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

@Component
public class PedidosRepositoryFake implements PedidosRepository {
    @Override
    public int countPedidosByCliente(String clienteCpf, LocalDateTime desde) {
        return 5;
    }
    
}
    