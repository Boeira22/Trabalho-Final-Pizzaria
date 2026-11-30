package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Descontos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.PedidosRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;

/*
 * Casos de teste - ClienteFiel (desconto de 7% para quem fez mais de 3 pedidos nos últimos 20 dias)
 * CT1: cliente com 0 pedidos nos últimos 20 dias                -> 0.0
 * CT2: cliente com 3 pedidos nos últimos 20 dias                -> 0.0  (limite: "mais de 3")
 * CT3: cliente com 4 pedidos nos últimos 20 dias                -> 0.07
 * CT4: cliente com 10 pedidos nos últimos 20 dias               -> 0.07
 * CT5: o repositório é consultado com o CPF do cliente e com a data de 20 dias atrás
 * CT6: o código da política é "ClienteFiel"
 */
class ClienteFielTest {
    private PedidosRepository pedidosRepository;
    private ClienteFiel politica;
    private Cliente cliente;

    @BeforeEach
    void setUp() {
        pedidosRepository = mock(PedidosRepository.class);
        politica = new ClienteFiel(pedidosRepository);
        cliente = new Cliente("9001", "Huguinho Pato", "51985744566", "Rua das Flores, 100", "huguinho.pato@email.com");
    }

    private void clienteFez(int pedidos) {
        when(pedidosRepository.countPedidosByCliente(anyString(), any(LocalDateTime.class))).thenReturn(pedidos);
    }

    @Test
    void ct1_zeroPedidosNaoTemDesconto() {
        clienteFez(0);
        assertEquals(0.0, politica.calcular(cliente, List.of()), 0.0001);
    }

    @Test
    void ct2_tresPedidosNaoTemDesconto() {
        clienteFez(3);
        assertEquals(0.0, politica.calcular(cliente, List.of()), 0.0001);
    }

    @Test
    void ct3_quatroPedidosDaSetePorCento() {
        clienteFez(4);
        assertEquals(0.07, politica.calcular(cliente, List.of()), 0.0001);
    }

    @Test
    void ct4_dezPedidosDaSetePorCento() {
        clienteFez(10);
        assertEquals(0.07, politica.calcular(cliente, List.of()), 0.0001);
    }

    @Test
    void ct5_consultaComCpfEDataDeVinteDiasAtras() {
        clienteFez(4);
        politica.calcular(cliente, List.of());

        ArgumentCaptor<String> cpf = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<LocalDateTime> desde = ArgumentCaptor.forClass(LocalDateTime.class);
        verify(pedidosRepository).countPedidosByCliente(cpf.capture(), desde.capture());

        assertEquals("9001", cpf.getValue());
        LocalDateTime esperado = LocalDateTime.now().minusDays(20);
        long diferencaSegundos = Math.abs(Duration.between(esperado, desde.getValue()).getSeconds());
        assertTrue(diferencaSegundos < 5, "A data consultada deveria ser 20 dias atrás");
    }

    @Test
    void ct6_codigo() {
        assertEquals("ClienteFiel", politica.getCodigo());
    }
}
