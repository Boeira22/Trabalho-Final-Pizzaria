package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/*
 * Casos de teste - ImpostoService (teste de integração, com o contexto do Spring)
 * Verifica que o Spring injeta todas as políticas e que, sem LEI_IMPOSTO, vale a lei padrão.
 * CT1: sem LEI_IMPOSTO definida, usa a lei padrão "Lei-2017"  -> imposto de 100 = 10.00
 * CT2: o Spring injetou as duas políticas (Lei-2017 e Lei-1903)
 * (O caso com LEI_IMPOSTO=Lei-1903 está em ImpostoServiceLeiConfiguradaIntegracaoTest)
 */
@SpringBootTest
class ImpostoServiceIntegracaoTest {
    @Autowired
    private ImpostoService impostoService;

    @Test
    void ct1_usaLei2017PorPadrao() {
        assertEquals(10.0, impostoService.calcularImposto(100.0), 0.01);
    }

    @Test
    void ct2_springInjetouAsDuasPoliticas() {
        assertTrue(impostoService.getCodigosImposto().containsAll(List.of("Lei-2017", "Lei-1903")));
    }
}
