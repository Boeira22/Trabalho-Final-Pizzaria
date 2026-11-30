package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Impostos;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/*
 * Casos de teste - ImpostoGradual (Lei-1903: 5% até 200, 10% até 500, 15% acima de 500)
 * Testa as bordas de cada faixa.
 * CT1: valor 100.00  -> 5.00   (faixa de 5%)
 * CT2: valor 200.00  -> 10.00  (borda: ainda 5%)
 * CT3: valor 200.01  -> 20.00  (passa para 10%)
 * CT4: valor 500.00  -> 50.00  (borda: ainda 10%)
 * CT5: valor 500.01  -> 75.00  (passa para 15%)
 * CT6: valor 1000.00 -> 150.00 (faixa de 15%)
 * CT7: o código é "Lei-1903"
 */
class ImpostoGradualTest {
    private final ImpostoGradual imposto = new ImpostoGradual();

    @Test
    void ct1_faixaCincoPorCento() {
        assertEquals(5.0, imposto.calcular(100.0), 0.01);
    }

    @Test
    void ct2_bordaDuzentos() {
        assertEquals(10.0, imposto.calcular(200.0), 0.01);
    }

    @Test
    void ct3_acimaDeDuzentos() {
        assertEquals(20.0, imposto.calcular(200.01), 0.01);
    }

    @Test
    void ct4_bordaQuinhentos() {
        assertEquals(50.0, imposto.calcular(500.0), 0.01);
    }

    @Test
    void ct5_acimaDeQuinhentos() {
        assertEquals(75.0, imposto.calcular(500.01), 0.01);
    }

    @Test
    void ct6_faixaQuinzePorCento() {
        assertEquals(150.0, imposto.calcular(1000.0), 0.01);
    }

    @Test
    void ct7_codigo() {
        assertEquals("Lei-1903", imposto.getCodigo());
    }
}
