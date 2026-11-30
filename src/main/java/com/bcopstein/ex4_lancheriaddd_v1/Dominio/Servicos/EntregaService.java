package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;

import java.util.Queue;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.springframework.stereotype.Service;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.PedidosRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;

// Setor de entregas simulado: um entregador, uma entrega por vez.
// PRONTO (aguardando entregador) -> TRANSPORTE -> ENTREGUE
@Service
public class EntregaService implements IEntregaService {
    private PedidosRepository pedidosRepository;
    private Queue<Pedido> filaEntregas;
    private Pedido emTransporte;
    private ScheduledExecutorService scheduler;

    public EntregaService(PedidosRepository pedidosRepository) {
        this.pedidosRepository = pedidosRepository;
        this.filaEntregas = new LinkedBlockingQueue<>();
        this.emTransporte = null;
        this.scheduler = Executors.newSingleThreadScheduledExecutor();
    }

    @Override
    public synchronized void chegadaDePedido(Pedido pedido) {
        filaEntregas.add(pedido);
        if (emTransporte == null) {
            atribuiEntregador(filaEntregas.poll());
        }
    }

    private synchronized void atribuiEntregador(Pedido pedido) {
        emTransporte = pedido; // reserva o entregador já
        scheduler.schedule(() -> saiParaEntrega(pedido), 2, TimeUnit.SECONDS);
    }

    private synchronized void saiParaEntrega(Pedido pedido) {
        registra(pedido, Pedido.Status.TRANSPORTE);
        scheduler.schedule(() -> pedidoEntregue(pedido), 5, TimeUnit.SECONDS);
    }

    private synchronized void pedidoEntregue(Pedido pedido) {
        registra(pedido, Pedido.Status.ENTREGUE);
        emTransporte = null;
        if (!filaEntregas.isEmpty()) {
            atribuiEntregador(filaEntregas.poll());
        }
    }

    private void registra(Pedido pedido, Pedido.Status status) {
        pedido.mudaStatus(status);
        pedidosRepository.atualizar(pedido);
        System.out.println("[Entrega] Pedido " + pedido.getId() + " registrado com status: " + status);
    }
}
