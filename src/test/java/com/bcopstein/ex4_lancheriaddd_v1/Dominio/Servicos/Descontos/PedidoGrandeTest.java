package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Descontos;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.ItemPedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Produto;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Receita;

/*
 * Casos de teste - PedidoGrande (desconto de 5% para pedidos com 10 unidades ou mais)
 * CT1: 1 item com 9 unidades                 -> 0.0
 * CT2: 1 item com 10 unidades                -> 0.05
 * CT3: 3 itens somando 10 unidades (3+3+4)   -> 0.05
 * CT4: 3 itens somando 9 unidades (3+3+3)    -> 0.0
 * CT5: lista vazia                           -> 0.0
 * CT6: o código da política é "PedidoGrande"
 */
class PedidoGrandeTest {
    private final PedidoGrande politica = new PedidoGrande();
    private final Cliente cliente = new Cliente("9001", "Huguinho Pato", "51985744566", "Rua das Flores, 100", "huguinho.pato@email.com");

    private ItemPedido item(long id, int quantidade) {
        Receita receita = new Receita(id, "Receita " + id, List.of());
        return new ItemPedido(new Produto(id, "Produto " + id, receita, 5000), quantidade);
    }

    @Test
    void ct1_noveUnidadesNaoTemDesconto() {
        assertEquals(0.0, politica.calcular(cliente, List.of(item(1, 9))), 0.0001);
    }

    @Test
    void ct2_dezUnidadesDaCincoPorCento() {
        assertEquals(0.05, politica.calcular(cliente, List.of(item(1, 10))), 0.0001);
    }

    @Test
    void ct3_variosItensSomandoDezDaCincoPorCento() {
        assertEquals(0.05, politica.calcular(cliente, List.of(item(1, 3), item(2, 3), item(3, 4))), 0.0001);
    }

    @Test
    void ct4_variosItensSomandoNoveNaoTemDesconto() {
        assertEquals(0.0, politica.calcular(cliente, List.of(item(1, 3), item(2, 3), item(3, 3))), 0.0001);
    }

    @Test
    void ct5_listaVaziaNaoTemDesconto() {
        assertEquals(0.0, politica.calcular(cliente, List.of()), 0.0001);
    }

    @Test
    void ct6_codigo() {
        assertEquals("PedidoGrande", politica.getCodigo());
    }
}
