package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/*
 * Casos de teste - ImpostoService com a lei configurada (teste de integração)
 * Simula a variável de ambiente LEI_IMPOSTO=Lei-1903.
 * CT1: imposto de 300 -> 30.00 (faixa de 10% do ImpostoGradual)
 * CT2: imposto de 100 -> 5.00  (faixa de 5%, prova que não está usando a Lei-2017)
 */
@SpringBootTest(properties = "LEI_IMPOSTO=Lei-1903")
class ImpostoServiceLeiConfiguradaIntegracaoTest {
    @Autowired
    private ImpostoService impostoService;

    @Test
    void ct1_trezentos() {
        assertEquals(30.0, impostoService.calcularImposto(300.0), 0.01);
    }

    @Test
    void ct2_cemUsaFaixaDeCincoPorCento() {
        assertEquals(5.0, impostoService.calcularImposto(100.0), 0.01);
    }
}
