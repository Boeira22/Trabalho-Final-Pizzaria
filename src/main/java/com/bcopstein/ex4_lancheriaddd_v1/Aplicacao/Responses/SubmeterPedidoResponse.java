package com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Responses;

import java.util.List;

public record SubmeterPedidoResponse(boolean aprovado, Long pedidoId, String status,
        double valor, double desconto, double impostos, double valorCobrado, List<String> itensIndisponiveis) {

}
