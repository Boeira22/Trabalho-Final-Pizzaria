package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.ItemPedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Produto;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Receita;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.AutenticacaoService;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.DescontoService;

/*
 * Casos de teste - Descontos (teste de integração: HTTP -> AdmController -> UC -> DescontoService -> políticas reais)
 * CT1: GET /adm/descontos -> 200 com os 3 códigos (PromocaoVerao, ClienteFiel, PedidoGrande)
 * CT2: PUT /adm/descontos/PedidoGrande/corrente -> 200, e um pedido com 10 unidades passa a ter 5% de desconto
 * CT3: PUT /adm/descontos/ClienteFiel/corrente -> 200, e o cliente 9001 (sem pedidos no banco) tem desconto 0.0
 * CT4: PUT /adm/descontos/Inexistente/corrente -> 404, e a política corrente continua a mesma (PedidoGrande)
 * (todas as chamadas usam o token do administrador, obtido com o login do UC12)
 */
@SpringBootTest
@AutoConfigureMockMvc
class DescontosIntegracaoTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DescontoService descontoService;

    @Autowired
    private AutenticacaoService autenticacaoService;

    private String auth; // "Bearer <token do admin>"

    private final Cliente cliente = new Cliente("9001", "Huguinho Pato", "51985744566", "Rua das Flores, 100", "huguinho.pato@email.com");

    private List<ItemPedido> dezUnidades() {
        Receita receita = new Receita(1, "Receita", List.of());
        return List.of(new ItemPedido(new Produto(1, "Pizza", receita, 5000), 10));
    }

    @BeforeEach
    void loginAdmin() {
        auth = "Bearer " + autenticacaoService.entrar("admin", "admin123").token();
    }

    @AfterEach
    void voltaAoPadrao() {
        descontoService.defineCorrente("PromocaoVerao");
    }

    @Test
    void ct1_listaOsTresCodigos() throws Exception {
        mockMvc.perform(get("/adm/descontos").header("Authorization", auth))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(3)))
            .andExpect(jsonPath("$", containsInAnyOrder("PromocaoVerao", "ClienteFiel", "PedidoGrande")));
    }

    @Test
    void ct2_definePedidoGrande() throws Exception {
        mockMvc.perform(put("/adm/descontos/PedidoGrande/corrente").header("Authorization", auth))
            .andExpect(status().isOk());
        assertEquals(0.05, descontoService.calcularDesconto(cliente, dezUnidades()), 0.0001);
    }

    @Test
    void ct3_defineClienteFiel() throws Exception {
        mockMvc.perform(put("/adm/descontos/ClienteFiel/corrente").header("Authorization", auth))
            .andExpect(status().isOk());
        assertEquals(0.0, descontoService.calcularDesconto(cliente, dezUnidades()), 0.0001);
    }

    @Test
    void ct4_codigoInexistenteDa404ENaoMuda() throws Exception {
        mockMvc.perform(put("/adm/descontos/PedidoGrande/corrente").header("Authorization", auth)).andExpect(status().isOk());
        mockMvc.perform(put("/adm/descontos/Inexistente/corrente").header("Authorization", auth))
            .andExpect(status().isNotFound());
        assertEquals(0.05, descontoService.calcularDesconto(cliente, dezUnidades()), 0.0001);
    }
}
