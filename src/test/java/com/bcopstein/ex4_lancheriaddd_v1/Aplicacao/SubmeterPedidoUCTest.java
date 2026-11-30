package com.bcopstein.ex4_lancheriaddd_v1.Aplicacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Requests.SubmeterPedidoRequest;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Responses.SubmeterPedidoResponse;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.ClientesRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.PedidosRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.ProdutosRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.ItemPedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Produto;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Receita;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.DescontoService;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.EstoqueService;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.ICozinhaService;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.IPagamentoService;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.ImpostoService;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.PedidoService;

/*
 * Casos de teste - SubmeterPedidoUC (UC6), teste unitário
 * O UC e o PedidoService são reais; repositórios, estoque, descontos e impostos são simulados com Mockito.
 * Cenário: Pizza calabresa = R$ 55,00 e Pizza margherita = R$ 40,00 (preços em centavos no Produto)
 *
 * CT1: 2 calabresas + 1 margherita, estoque ok, desconto de 10%, imposto de R$ 15,00
 *      -> aprovado, status APROVADO, valor 150,00, desconto 15,00, impostos 15,00, valorCobrado 150,00;
 *         dá baixa no estoque e salva o pedido no repositório
 * CT2: mesmo pedido sem desconto (0%) -> valorCobrado = valor + impostos = 165,00
 * CT3: estoque não atende a margherita -> negado (status NEGADO), lista "Pizza margherita" como indisponível,
 *      valores zerados, NÃO dá baixa no estoque e NÃO salva o pedido
 * CT4: cliente inexistente -> IllegalArgumentException e o PedidoService nem é acionado
 * CT5: pedido sem itens (lista vazia e null) -> IllegalArgumentException
 * CT6: produto inexistente -> IllegalArgumentException
 * CT7: quantidade zero ou negativa -> IllegalArgumentException
 * CT8: o desconto é calculado para o cliente certo e com os itens traduzidos do request (produto + quantidade)
 */
class SubmeterPedidoUCTest {
    private ClientesRepository clientesRepository;
    private ProdutosRepository produtosRepository;
    private PedidosRepository pedidosRepository;
    private EstoqueService estoqueService;
    private DescontoService descontoService;
    private ImpostoService impostoService;
    private SubmeterPedidoUC uc;

    private final Cliente cliente = new Cliente("9001", "Huguinho Pato", "51985744566", "Rua das Flores, 100", "huguinho.pato@email.com");
    private final Receita receita = new Receita(1, "Receita", List.of());
    private final Produto calabresa = new Produto(1, "Pizza calabresa", receita, 5500);
    private final Produto margherita = new Produto(3, "Pizza margherita", receita, 4000);

    // 2 calabresas + 1 margherita
    private final SubmeterPedidoRequest pedidoPadrao = new SubmeterPedidoRequest("9001",
        List.of(new SubmeterPedidoRequest.Item(1, 2), new SubmeterPedidoRequest.Item(3, 1)));

    @BeforeEach
    void setUp() {
        clientesRepository = mock(ClientesRepository.class);
        produtosRepository = mock(ProdutosRepository.class);
        pedidosRepository = mock(PedidosRepository.class);
        estoqueService = mock(EstoqueService.class);
        descontoService = mock(DescontoService.class);
        impostoService = mock(ImpostoService.class);

        PedidoService pedidoService = new PedidoService(pedidosRepository, descontoService, impostoService,
            estoqueService, mock(IPagamentoService.class), mock(ICozinhaService.class));
        uc = new SubmeterPedidoUC(pedidoService, clientesRepository, produtosRepository);

        when(clientesRepository.buscarPorCpf("9001")).thenReturn(cliente);
        when(produtosRepository.recuperaProdutoPorid(1)).thenReturn(calabresa);
        when(produtosRepository.recuperaProdutoPorid(3)).thenReturn(margherita);
        when(estoqueService.itensIndisponiveis(anyList())).thenReturn(List.of());
        when(descontoService.calcularDesconto(any(), anyList())).thenReturn(0.10);
        when(impostoService.calcularImposto(anyDouble())).thenReturn(15.0);
    }

    @Test
    void ct1_pedidoAprovadoComValoresCalculados() {
        SubmeterPedidoResponse resp = uc.run(pedidoPadrao);

        assertTrue(resp.aprovado());
        assertEquals("APROVADO", resp.status());
        assertEquals(150.0, resp.valor(), 0.001);
        assertEquals(15.0, resp.desconto(), 0.001);
        assertEquals(15.0, resp.impostos(), 0.001);
        assertEquals(150.0, resp.valorCobrado(), 0.001);
        assertTrue(resp.itensIndisponiveis().isEmpty());

        verify(impostoService).calcularImposto(150.0); // imposto sobre o somatório dos itens
        verify(estoqueService).baixa(anyList());
        ArgumentCaptor<Pedido> salvo = ArgumentCaptor.forClass(Pedido.class);
        verify(pedidosRepository).salvar(salvo.capture());
        assertEquals(Pedido.Status.APROVADO, salvo.getValue().getStatus());
        assertEquals("9001", salvo.getValue().getCliente().getCpf());
    }

    @Test
    void ct2_semDescontoCobraValorMaisImposto() {
        when(descontoService.calcularDesconto(any(), anyList())).thenReturn(0.0);

        SubmeterPedidoResponse resp = uc.run(pedidoPadrao);

        assertTrue(resp.aprovado());
        assertEquals(0.0, resp.desconto(), 0.001);
        assertEquals(165.0, resp.valorCobrado(), 0.001);
    }

    @Test
    void ct3_faltaDeIngredienteNegaOPedido() {
        when(estoqueService.itensIndisponiveis(anyList())).thenReturn(List.of(new ItemPedido(margherita, 1)));

        SubmeterPedidoResponse resp = uc.run(pedidoPadrao);

        assertFalse(resp.aprovado());
        assertEquals("NEGADO", resp.status());
        assertNull(resp.pedidoId());
        assertEquals(List.of("Pizza margherita"), resp.itensIndisponiveis());
        assertEquals(0.0, resp.valorCobrado(), 0.001);
        verify(estoqueService, never()).baixa(anyList());
        verify(pedidosRepository, never()).salvar(any());
    }

    @Test
    void ct4_clienteInexistente() {
        SubmeterPedidoRequest req = new SubmeterPedidoRequest("0000", pedidoPadrao.itens());

        assertThrows(IllegalArgumentException.class, () -> uc.run(req));
        verify(estoqueService, never()).itensIndisponiveis(anyList());
        verify(pedidosRepository, never()).salvar(any());
    }

    @Test
    void ct5_pedidoSemItens() {
        assertThrows(IllegalArgumentException.class, () -> uc.run(new SubmeterPedidoRequest("9001", List.of())));
        assertThrows(IllegalArgumentException.class, () -> uc.run(new SubmeterPedidoRequest("9001", null)));
        verify(pedidosRepository, never()).salvar(any());
    }

    @Test
    void ct6_produtoInexistente() {
        SubmeterPedidoRequest req = new SubmeterPedidoRequest("9001", List.of(new SubmeterPedidoRequest.Item(99, 1)));

        assertThrows(IllegalArgumentException.class, () -> uc.run(req));
        verify(pedidosRepository, never()).salvar(any());
    }

    @Test
    void ct7_quantidadeInvalida() {
        SubmeterPedidoRequest zero = new SubmeterPedidoRequest("9001", List.of(new SubmeterPedidoRequest.Item(1, 0)));
        SubmeterPedidoRequest negativa = new SubmeterPedidoRequest("9001", List.of(new SubmeterPedidoRequest.Item(1, -2)));

        assertThrows(IllegalArgumentException.class, () -> uc.run(zero));
        assertThrows(IllegalArgumentException.class, () -> uc.run(negativa));
        verify(pedidosRepository, never()).salvar(any());
    }

    @SuppressWarnings("unchecked")
    @Test
    void ct8_descontoRecebeClienteEItensTraduzidos() {
        uc.run(pedidoPadrao);

        ArgumentCaptor<List<ItemPedido>> itens = ArgumentCaptor.forClass(List.class);
        verify(descontoService).calcularDesconto(org.mockito.ArgumentMatchers.eq(cliente), itens.capture());
        assertEquals(2, itens.getValue().size());
        assertEquals("Pizza calabresa", itens.getValue().get(0).getItem().getDescricao());
        assertEquals(2, itens.getValue().get(0).getQuantidade());
        assertEquals("Pizza margherita", itens.getValue().get(1).getItem().getDescricao());
        assertEquals(1, itens.getValue().get(1).getQuantidade());
    }
}
