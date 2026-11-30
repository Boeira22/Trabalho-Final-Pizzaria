package com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Responses;

import java.time.LocalDateTime;

public record PedidoEntregueResponse(long id, LocalDateTime dataHoraEntrega, double valorCobrado) {}
