package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.PedidosRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.ItemPedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.ResultadoSubmissao;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.ResultadoPagamento;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.ResultadoCancelamento;

@Service 
public class PedidoService {
    private final PedidosRepository pedidosRepository;
    private final DescontoService descontoService;
    private final ImpostoService impostoService;
    private final EstoqueService estoqueService;
    private final IPagamentoService pagamentoService;
    private final ICozinhaService cozinhaService;

    public PedidoService(PedidosRepository pedidosRepository, DescontoService descontoService, ImpostoService impostoService, EstoqueService estoqueService, IPagamentoService pagamentoService, ICozinhaService cozinhaService) {
        this.pedidosRepository = pedidosRepository;
        this.descontoService = descontoService;
        this.impostoService = impostoService;
        this.estoqueService = estoqueService;
        this.pagamentoService = pagamentoService;
        this.cozinhaService = cozinhaService;
    }

   public ResultadoSubmissao submeterPedido(Cliente cliente, List<ItemPedido> itens) {
    List<ItemPedido> indisponiveis = estoqueService.itensIndisponiveis(itens);
    if (!indisponiveis.isEmpty()) {
        return new ResultadoSubmissao(null, indisponiveis);
    }
    double valor = calculaValorTotal(itens);
    double desconto = valor * descontoService.calcularDesconto(cliente, itens);
    double impostos = impostoService.calcularImposto(valor);
    double valorCobrado = valor - desconto + impostos;

    Pedido pedido = new Pedido(cliente, LocalDateTime.now(), itens, valor, impostos, desconto, valorCobrado);
    pedido.mudaStatus(Pedido.Status.APROVADO);
    estoqueService.baixa(itens);
    pedidosRepository.salvar(pedido);
    return new ResultadoSubmissao(pedido, List.of());
}

    private double calculaValorTotal(List<ItemPedido> itens) {
        return (itens.stream().mapToDouble(item -> item.getItem().getPreco() * item.getQuantidade()).sum())/100.0;
    }

    // UC9: só paga pedido APROVADO; depois de pago vai para a cozinha (e de lá para a entrega)
    public ResultadoPagamento pagarPedido(long id) {
        Pedido pedido = pedidosRepository.buscarPorId(id);
        if (pedido == null) return ResultadoPagamento.NAO_ENCONTRADO;
        if (pedido.getStatus() != Pedido.Status.APROVADO) return ResultadoPagamento.STATUS_INVALIDO;
        if (!pagamentoService.processaPagamento(pedido)) return ResultadoPagamento.RECUSADO;
        pedido.mudaStatus(Pedido.Status.PAGO);
        pedidosRepository.atualizar(pedido);
        cozinhaService.chegadaDePedido(pedido);
        return ResultadoPagamento.PAGO;
    }

    // UC7: devolve o status atual do pedido, ou null se o pedido não existe
    public Pedido.Status consultarStatus(long id) {
        Pedido pedido = pedidosRepository.buscarPorId(id);
        if (pedido == null) return null;
        return pedido.getStatus();
    }

    // UC8: só cancela pedido APROVADO (aprovado, mas ainda não pago) e devolve o estoque
    public ResultadoCancelamento cancelarPedido(long id) {
        Pedido pedido = pedidosRepository.buscarPorId(id);
        if (pedido == null) return ResultadoCancelamento.NAO_ENCONTRADO;
        if (pedido.getStatus() != Pedido.Status.APROVADO) return ResultadoCancelamento.STATUS_INVALIDO;
        pedido.mudaStatus(Pedido.Status.CANCELADO);
        estoqueService.devolve(pedido.getItens()); // o UC6 deu baixa na aprovação; agora as porções voltam
        pedidosRepository.atualizar(pedido);
        return ResultadoCancelamento.CANCELADO;
    }
}
