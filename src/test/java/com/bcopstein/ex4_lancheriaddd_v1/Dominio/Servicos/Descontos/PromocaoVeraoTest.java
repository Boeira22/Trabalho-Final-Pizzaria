package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Descontos;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import org.junit.jupiter.api.Test;

/*
 * Casos de teste - PromocaoVerao (10% em dezembro, janeiro e fevereiro)
 * A data é fixada com Clock.fixed(...), passado pelo construtor.
 * CT1: 30 de novembro     -> 0.0  (véspera do verão)
 * CT2: 1º de dezembro     -> 0.1
 * CT3: 15 de janeiro      -> 0.1
 * CT4: 28 de fevereiro    -> 0.1
 * CT5: 1º de março        -> 0.0  (fim do verão)
 * CT6: 15 de julho        -> 0.0
 * CT7: o código da política é "PromocaoVerao"
 */
class PromocaoVeraoTest {
    private static final ZoneId ZONA = ZoneId.of("America/Sao_Paulo");

    private PromocaoVerao politicaEm(int ano, int mes, int dia) {
        Clock clock = Clock.fixed(LocalDate.of(ano, mes, dia).atTime(12, 0).atZone(ZONA).toInstant(), ZONA);
        return new PromocaoVerao(clock);
    }

    @Test
    void ct1_novembroNaoTemDesconto() {
        assertEquals(0.0, politicaEm(2026, 11, 30).calcular(null, List.of()), 0.0001);
    }

    @Test
    void ct2_dezembroDaDezPorCento() {
        assertEquals(0.1, politicaEm(2026, 12, 1).calcular(null, List.of()), 0.0001);
    }

    @Test
    void ct3_janeiroDaDezPorCento() {
        assertEquals(0.1, politicaEm(2027, 1, 15).calcular(null, List.of()), 0.0001);
    }

    @Test
    void ct4_fevereiroDaDezPorCento() {
        assertEquals(0.1, politicaEm(2027, 2, 28).calcular(null, List.of()), 0.0001);
    }

    @Test
    void ct5_marcoNaoTemDesconto() {
        assertEquals(0.0, politicaEm(2027, 3, 1).calcular(null, List.of()), 0.0001);
    }

    @Test
    void ct6_julhoNaoTemDesconto() {
        assertEquals(0.0, politicaEm(2027, 7, 15).calcular(null, List.of()), 0.0001);
    }

    @Test
    void ct7_codigo() {
        assertEquals("PromocaoVerao", politicaEm(2026, 11, 30).getCodigo());
    }
}
