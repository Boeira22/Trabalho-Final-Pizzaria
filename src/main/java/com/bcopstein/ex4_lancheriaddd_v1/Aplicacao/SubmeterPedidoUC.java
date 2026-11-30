package com.bcopstein.ex4_lancheriaddd_v1.Aplicacao;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Requests.SubmeterPedidoRequest;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Responses.SubmeterPedidoResponse;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.ClientesRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.ProdutosRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.ItemPedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Produto;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.ResultadoSubmissao;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.PedidoService;

@Component
public class SubmeterPedidoUC {
    private PedidoService pedidoService;
    private ClientesRepository clientesRepository;
    private ProdutosRepository produtosRepository;

    public SubmeterPedidoUC(PedidoService pedidoService, ClientesRepository clientesRepository,
            ProdutosRepository produtosRepository) {
        this.pedidoService = pedidoService;
        this.clientesRepository = clientesRepository;
        this.produtosRepository = produtosRepository;
    }

    public SubmeterPedidoResponse run(SubmeterPedidoRequest request) {
        Cliente cliente = clientesRepository.buscarPorCpf(request.cpf());
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente não encontrado: " + request.cpf());
        }
        if (request.itens() == null || request.itens().isEmpty()) {
            throw new IllegalArgumentException("Pedido sem itens");
        }

        // Traduz o request (ids) em itens de domínio (produtos completos)
        List<ItemPedido> itens = new ArrayList<>();
        for (SubmeterPedidoRequest.Item item : request.itens()) {
            Produto produto = produtosRepository.recuperaProdutoPorid(item.produtoId());
            if (produto == null) {
                throw new IllegalArgumentException("Produto não encontrado: " + item.produtoId());
            }
            if (item.quantidade() <= 0) {
                throw new IllegalArgumentException("Quantidade inválida para o produto " + item.produtoId());
            }
            itens.add(new ItemPedido(produto, item.quantidade()));
        }

        ResultadoSubmissao r = pedidoService.submeterPedido(cliente, itens);
        if (!r.aprovado()) {
            List<String> indisponiveis = r.itensIndisponiveis().stream()
                .map(i -> i.getItem().getDescricao())
                .toList();
            return new SubmeterPedidoResponse(false, null, "NEGADO", 0, 0, 0, 0, indisponiveis);
        }
        Pedido pedido = r.pedido();
        return new SubmeterPedidoResponse(true, pedido.getId(), pedido.getStatus().name(),
            pedido.getValor(), pedido.getDesconto(), pedido.getImpostos(), pedido.getValorCobrado(), List.of());
    }
}
