package com.bcopstein.ex4_lancheriaddd_v1.Aplicacao;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Component;

import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Responses.PedidoEntregueResponse;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.PedidoService;

@Component
public class ListarPedidosEntreguesUC {
    private PedidoService pedidoService;

    public ListarPedidosEntreguesUC(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    public List<PedidoEntregueResponse> run(String cpf, LocalDate inicio, LocalDate fim) {
        return pedidoService.listarEntregues(cpf, inicio, fim).stream()
            .map(p -> new PedidoEntregueResponse(p.getId(), pedidoService.dataEntrega(p).orElse(null),
                                                 p.getValorCobrado()))
            .toList();
    }
}
