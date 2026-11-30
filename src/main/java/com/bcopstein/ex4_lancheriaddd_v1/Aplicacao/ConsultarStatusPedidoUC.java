package com.bcopstein.ex4_lancheriaddd_v1.Aplicacao;

import org.springframework.stereotype.Component;

import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Responses.StatusPedidoResponse;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.PedidoService;

@Component
public class ConsultarStatusPedidoUC {
    private PedidoService pedidoService;

    public ConsultarStatusPedidoUC(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    // Devolve null se o pedido não existe (o controller transforma em 404)
    public StatusPedidoResponse run(long id) {
        Pedido.Status status = pedidoService.consultarStatus(id);
        if (status == null) return null;
        return new StatusPedidoResponse(id, status.name());
    }
}