package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;

import java.util.Queue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import org.springframework.stereotype.Service;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.PedidosRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;

@Service
public class CozinhaService implements ICozinhaService {
    private Queue<Pedido> filaEntrada;
    private Pedido emPreparacao;
    private final PedidosRepository pedidosRepository;
    private IEntregaService entregaService;

    private ScheduledExecutorService scheduler;

    public CozinhaService(PedidosRepository pedidosRepository, IEntregaService entregaService) {
        this.pedidosRepository = pedidosRepository;
        this.entregaService = entregaService;
        filaEntrada = new LinkedBlockingQueue<Pedido>();
        emPreparacao = null;
        scheduler = Executors.newSingleThreadScheduledExecutor();
    }

    private synchronized void colocaEmPreparacao(Pedido pedido){
        registra(pedido, Pedido.Status.PREPARACAO);
        emPreparacao = pedido;
        // Agenda pedidoPronto para ser chamado em 5 segundos
        scheduler.schedule(() -> pedidoPronto(), 5, TimeUnit.SECONDS);
    }

    @Override
    public synchronized void chegadaDePedido(Pedido p) {
        registra(p, Pedido.Status.AGUARDANDO);
        filaEntrada.add(p);
        if (emPreparacao == null) {
            colocaEmPreparacao(filaEntrada.poll());
        }
    }

    @Override
    public synchronized void pedidoPronto() {
        registra(emPreparacao, Pedido.Status.PRONTO);
        entregaService.chegadaDePedido(emPreparacao);
        emPreparacao = null;
        if (!filaEntrada.isEmpty()){
            colocaEmPreparacao(filaEntrada.poll());
        }
    }

    private void registra(Pedido pedido, Pedido.Status status) {
        pedido.mudaStatus(status);
        pedidosRepository.atualizar(pedido);

        System.out.println("Pedido " + pedido.getId() + " registrado com status: " + status);
    }
}
