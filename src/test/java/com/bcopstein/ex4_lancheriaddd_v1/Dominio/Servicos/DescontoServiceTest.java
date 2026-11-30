package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.ItemPedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Descontos.PoliticaDescontos;

/*
 * Casos de teste - DescontoService (teste unitário, com as políticas simuladas pelo Mockito)
 * CT1: getCodigosDesconto lista os códigos de todas as políticas recebidas
 * CT2: sem definir nada, a política corrente é "PromocaoVerao" (valor padrão)
 * CT3: defineCorrente com código válido -> true, e calcularDesconto passa a delegar para essa política
 * CT4: defineCorrente com código inválido -> false, e a política corrente não muda
 * CT5: calcularDesconto repassa o cliente e os itens para a política corrente e devolve o valor dela
 * CT6: se a política corrente não estiver na lista, calcularDesconto devolve 0.0
 */
class DescontoServiceTest {
    private PoliticaDescontos verao;
    private PoliticaDescontos fiel;
    private PoliticaDescontos grande;
    private DescontoService service;
    private Cliente cliente;
    private List<ItemPedido> itens;

    private PoliticaDescontos politica(String codigo, double valor) {
        PoliticaDescontos p = mock(PoliticaDescontos.class);
        when(p.getCodigo()).thenReturn(codigo);
        when(p.calcular(any(), any())).thenReturn(valor);
        return p;
    }

    @BeforeEach
    void setUp() {
        verao = politica("PromocaoVerao", 0.1);
        fiel = politica("ClienteFiel", 0.07);
        grande = politica("PedidoGrande", 0.05);
        service = new DescontoService(List.of(verao, fiel, grande));
        cliente = new Cliente("9001", "Huguinho Pato", "51985744566", "Rua das Flores, 100", "huguinho.pato@email.com");
        itens = List.of();
    }

    @Test
    void ct1_listaOsTresCodigos() {
        assertEquals(List.of("PromocaoVerao", "ClienteFiel", "PedidoGrande"), service.getCodigosDesconto());
    }

    @Test
    void ct2_padraoEPromocaoVerao() {
        assertEquals(0.1, service.calcularDesconto(cliente, itens), 0.0001);
    }

    @Test
    void ct3_codigoValidoTrocaAPolitica() {
        assertTrue(service.defineCorrente("ClienteFiel"));
        assertEquals(0.07, service.calcularDesconto(cliente, itens), 0.0001);
        verify(fiel).calcular(cliente, itens);
        verify(verao, never()).calcular(any(), any());
    }

    @Test
    void ct4_codigoInvalidoNaoTrocaAPolitica() {
        service.defineCorrente("PedidoGrande");
        assertFalse(service.defineCorrente("PromocaoInexistente"));
        assertEquals(0.05, service.calcularDesconto(cliente, itens), 0.0001);
    }

    @Test
    void ct5_delegaParaAPoliticaCorrente() {
        service.defineCorrente("PedidoGrande");
        double desconto = service.calcularDesconto(cliente, itens);
        verify(grande).calcular(cliente, itens);
        assertEquals(0.05, desconto, 0.0001);
    }

    @Test
    void ct6_semPoliticaCorrenteNaListaDevolveZero() {
        DescontoService semVerao = new DescontoService(List.of(fiel, grande));
        assertEquals(0.0, semVerao.calcularDesconto(cliente, itens), 0.0001);
    }
}
