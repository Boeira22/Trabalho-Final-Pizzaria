package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Impostos.ImpostoGradual;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Impostos.ImpostoUnico;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Impostos.PoliticaImpostos;

/*
 * Casos de teste - ImpostoService (teste unitário)
 * CT1: com a lei "Lei-2017", calcularImposto(100) usa o ImpostoUnico     -> 10.00
 * CT2: com a lei "Lei-1903", calcularImposto(300) usa o ImpostoGradual   -> 30.00
 * CT3: com a lei "Lei-1903", calcularImposto(600)                        -> 90.00
 * CT4: lei inexistente -> IllegalArgumentException no construtor, com a lei na mensagem
 * CT5: getCodigosImposto lista as duas leis
 */
class ImpostoServiceTest {
    private final List<PoliticaImpostos> politicas = List.of(new ImpostoUnico(), new ImpostoGradual());

    @Test
    void ct1_lei2017UsaImpostoUnico() {
        ImpostoService service = new ImpostoService(politicas, "Lei-2017");
        assertEquals(10.0, service.calcularImposto(100.0), 0.01);
    }

    @Test
    void ct2_lei1903UsaImpostoGradual() {
        ImpostoService service = new ImpostoService(politicas, "Lei-1903");
        assertEquals(30.0, service.calcularImposto(300.0), 0.01);
    }

    @Test
    void ct3_lei1903FaixaAlta() {
        ImpostoService service = new ImpostoService(politicas, "Lei-1903");
        assertEquals(90.0, service.calcularImposto(600.0), 0.01);
    }

    @Test
    void ct4_leiInexistenteLancaExcecao() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
            () -> new ImpostoService(politicas, "Lei-9999"));
        assertTrue(e.getMessage().contains("Lei-9999"));
    }

    @Test
    void ct5_listaAsLeis() {
        ImpostoService service = new ImpostoService(politicas, "Lei-2017");
        assertEquals(List.of("Lei-2017", "Lei-1903"), service.getCodigosImposto());
    }
}
