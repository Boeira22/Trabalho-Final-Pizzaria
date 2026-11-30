package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.PedidosRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.ResultadoCancelamento;

/*
 * Casos de teste - PedidoService: UC7 (status), UC8 (cancelar) e UC10 (entregues entre datas)
 * O repositório e os outros serviços são simulados com Mockito.
 * UC7 CT1: pedido existente -> devolve o status
 * UC7 CT2: pedido inexistente -> null
 * UC8 CT3: pedido APROVADO -> CANCELADO, devolve o estoque e atualiza no repositório
 * UC8 CT4: pedido PAGO -> STATUS_INVALIDO, não devolve estoque nem atualiza
 * UC8 CT5: pedido inexistente -> NAO_ENCONTRADO
 * UC10 CT6: pedido entregue hoje, período incluindo hoje -> aparece
 * UC10 CT7: período no passado -> lista vazia
 * UC10 CT8: pedido ainda não entregue -> não aparece
 * UC10 CT9: fim = hoje (o dia inteiro conta) -> aparece
 * UC10 CT10: fim antes do inicio -> IllegalArgumentException
 */
class PedidoServiceAcompanhamentoTest {
    private PedidosRepository repo;
    private EstoqueService estoqueService;
    private PedidoService service;
    private final Cliente cliente = new Cliente("9001", "Huguinho Pato", "51985744566", "Rua das Flores, 100", "huguinho.pato@email.com");
    private final LocalDate hoje = LocalDate.now();

    @BeforeEach
    void setUp() {
        repo = mock(PedidosRepository.class);
        estoqueService = mock(EstoqueService.class);
        service = new PedidoService(repo, mock(DescontoService.class), mock(ImpostoService.class),
            estoqueService, mock(IPagamentoService.class), mock(ICozinhaService.class));
    }

    private Pedido pedido(Pedido.Status... status) {
        Pedido p = new Pedido(cliente, null, List.of(), 100.0, 10.0, 0.0, 110.0);
        for (Pedido.Status s : status) {
            p.mudaStatus(s);
        }
        return p;
    }

    private Pedido entregue() {
        return pedido(Pedido.Status.APROVADO, Pedido.Status.PAGO, Pedido.Status.AGUARDANDO, Pedido.Status.PREPARACAO,
            Pedido.Status.PRONTO, Pedido.Status.TRANSPORTE, Pedido.Status.ENTREGUE);
    }

    @Test
    void ct1_statusDePedidoExistente() {
        when(repo.buscarPorId(1L)).thenReturn(pedido(Pedido.Status.APROVADO));
        assertEquals(Pedido.Status.APROVADO, service.consultarStatus(1L));
    }

    @Test
    void ct2_statusDePedidoInexistente() {
        assertNull(service.consultarStatus(99L));
    }

    @Test
    void ct3_cancelaAprovado() {
        Pedido p = pedido(Pedido.Status.APROVADO);
        when(repo.buscarPorId(1L)).thenReturn(p);
        assertEquals(ResultadoCancelamento.CANCELADO, service.cancelarPedido(1L));
        assertEquals(Pedido.Status.CANCELADO, p.getStatus());
        verify(estoqueService).devolve(p.getItens());
        verify(repo).atualizar(p);
    }

    @Test
    void ct4_naoCancelaPago() {
        Pedido p = pedido(Pedido.Status.APROVADO, Pedido.Status.PAGO);
        when(repo.buscarPorId(1L)).thenReturn(p);
        assertEquals(ResultadoCancelamento.STATUS_INVALIDO, service.cancelarPedido(1L));
        assertEquals(Pedido.Status.PAGO, p.getStatus());
        verify(estoqueService, never()).devolve(any());
        verify(repo, never()).atualizar(any());
    }

    @Test
    void ct5_cancelaInexistente() {
        assertEquals(ResultadoCancelamento.NAO_ENCONTRADO, service.cancelarPedido(99L));
    }

    @Test
    void ct6_entregueHojeAparece() {
        when(repo.listarPorCliente("9001")).thenReturn(List.of(entregue()));
        assertEquals(1, service.listarEntregues("9001", hoje.minusDays(5), hoje.plusDays(5)).size());
    }

    @Test
    void ct7_periodoNoPassadoDaListaVazia() {
        when(repo.listarPorCliente("9001")).thenReturn(List.of(entregue()));
        assertTrue(service.listarEntregues("9001", hoje.minusDays(30), hoje.minusDays(10)).isEmpty());
    }

    @Test
    void ct8_naoEntregueNaoAparece() {
        when(repo.listarPorCliente("9001")).thenReturn(List.of(pedido(Pedido.Status.APROVADO, Pedido.Status.PAGO)));
        assertTrue(service.listarEntregues("9001", hoje.minusDays(5), hoje.plusDays(5)).isEmpty());
    }

    @Test
    void ct9_fimHojeIncluiODiaInteiro() {
        when(repo.listarPorCliente("9001")).thenReturn(List.of(entregue()));
        assertEquals(1, service.listarEntregues("9001", hoje, hoje).size());
    }

    @Test
    void ct10_fimAntesDoInicio() {
        assertThrows(IllegalArgumentException.class,
            () -> service.listarEntregues("9001", hoje, hoje.minusDays(1)));
    }
}
