package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Impostos;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/*
 * Casos de teste - ImpostoUnico (Lei-2017: 10% sobre o valor)
 * CT1: valor 100.00  -> 10.00
 * CT2: valor 0.00    -> 0.00
 * CT3: valor 59.90   -> 5.99
 * CT4: o código é "Lei-2017"
 */
class ImpostoUnicoTest {
    private final ImpostoUnico imposto = new ImpostoUnico();

    @Test
    void ct1_cem() {
        assertEquals(10.0, imposto.calcular(100.0), 0.001);
    }

    @Test
    void ct2_zero() {
        assertEquals(0.0, imposto.calcular(0.0), 0.001);
    }

    @Test
    void ct3_valorQuebrado() {
        assertEquals(5.99, imposto.calcular(59.90), 0.001);
    }

    @Test
    void ct4_codigo() {
        assertEquals("Lei-2017", imposto.getCodigo());
    }
}
