package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao;

import static org.hamcrest.Matchers.contains;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.DescontoService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/*
 * Casos de teste - SubmeterPedidoUC (UC6), teste de integração
 * HTTP -> AutenticacaoInterceptor -> PedidoController -> SubmeterPedidoUC -> PedidoService
 *      -> EstoqueService / DescontoService / ImpostoService reais -> repositórios JPA -> H2 (data.sql)
 * O cliente faz login pelo UC12 (huguinho/123, CPF 9001). A política de desconto é fixada em "PedidoGrande"
 * (5% só com 10 ou mais unidades) para o resultado não depender do mês; o imposto é a Lei-2017 (10%).
 *
 * CT1: sem token -> 401 e nenhum pedido é gravado
 * CT2: 2 calabresas (R$ 55) + 1 margherita (R$ 40) -> 200, APROVADO, valor 150, desconto 0, impostos 15,
 *      valorCobrado 165; o pedido fica no banco como APROVADO (conferido pelo UC7)
 *      e o estoque de disco de pizza (ingrediente 1) diminui 3 porções
 * CT3: 10 margheritas -> desconto PedidoGrande de 5%: valor 400, desconto 20, impostos 40, valorCobrado 420
 * CT4: 31 calabresas (estoque tem 30 porções) -> 409, NEGADO, "Pizza calabresa" indisponível, estoque inalterado
 * CT5: produto inexistente -> 400
 * CT6: o CPF do corpo é ignorado: o pedido é sempre do usuário logado (9001), mesmo enviando "9002"
 * CT7: token de administrador -> 403 (submeter pedido é só para cliente)
 */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class SubmeterPedidoIntegracaoTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DescontoService descontoService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final ObjectMapper json = new ObjectMapper();
    private String auth; // "Bearer <token do huguinho>"

    private String login(String usuario, String senha) throws Exception {
        String body = mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"usuario\":\"" + usuario + "\",\"senha\":\"" + senha + "\"}"))
            .andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
        return "Bearer " + json.readTree(body).get("token").asText();
    }

    private static String pedido(String itensJson) {
        return "{\"itens\":[" + itensJson + "]}";
    }

    private int pedidosNoBanco() {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM pedidos", Integer.class);
    }

    private int estoque(long ingredienteId) {
        return jdbcTemplate.queryForObject("SELECT quantidade FROM itensEstoque WHERE ingrediente_id = ?",
            Integer.class, ingredienteId);
    }

    @BeforeEach
    void setUp() throws Exception {
        descontoService.defineCorrente("PedidoGrande");
        auth = login("huguinho", "123");
    }

    @AfterEach
    void voltaAoPadrao() {
        descontoService.defineCorrente("PromocaoVerao");
    }

    @Test
    void ct1_semTokenDa401() throws Exception {
        int antes = pedidosNoBanco();
        mockMvc.perform(post("/pedidos").contentType(MediaType.APPLICATION_JSON)
                .content(pedido("{\"produtoId\":1,\"quantidade\":1}")))
            .andExpect(status().isUnauthorized());
        assertEquals(antes, pedidosNoBanco());
    }

    @Test
    void ct2_pedidoAprovadoEGravado() throws Exception {
        int discosAntes = estoque(1);

        String body = mockMvc.perform(post("/pedidos").header("Authorization", auth)
                .contentType(MediaType.APPLICATION_JSON)
                .content(pedido("{\"produtoId\":1,\"quantidade\":2},{\"produtoId\":3,\"quantidade\":1}")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.aprovado").value(true))
            .andExpect(jsonPath("$.status").value("APROVADO"))
            .andExpect(jsonPath("$.valor").value(150.0))
            .andExpect(jsonPath("$.desconto").value(0.0))
            .andExpect(jsonPath("$.impostos").value(15.0))
            .andExpect(jsonPath("$.valorCobrado").value(165.0))
            .andReturn().getResponse().getContentAsString();

        long id = json.readTree(body).get("pedidoId").asLong();
        mockMvc.perform(get("/pedidos/" + id + "/status").header("Authorization", auth))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("APROVADO"));
        assertEquals(discosAntes - 3, estoque(1));
    }

    @Test
    void ct3_pedidoGrandeTemDesconto() throws Exception {
        mockMvc.perform(post("/pedidos").header("Authorization", auth)
                .contentType(MediaType.APPLICATION_JSON)
                .content(pedido("{\"produtoId\":3,\"quantidade\":10}")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.valor").value(400.0))
            .andExpect(jsonPath("$.desconto").value(20.0))
            .andExpect(jsonPath("$.impostos").value(40.0))
            .andExpect(jsonPath("$.valorCobrado").value(420.0));
    }

    @Test
    void ct4_faltaDeIngredienteDa409() throws Exception {
        int discosAntes = estoque(1);
        int pedidosAntes = pedidosNoBanco();

        mockMvc.perform(post("/pedidos").header("Authorization", auth)
                .contentType(MediaType.APPLICATION_JSON)
                .content(pedido("{\"produtoId\":1,\"quantidade\":31}")))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.aprovado").value(false))
            .andExpect(jsonPath("$.status").value("NEGADO"))
            .andExpect(jsonPath("$.itensIndisponiveis", contains("Pizza calabresa")));

        assertEquals(discosAntes, estoque(1));
        assertEquals(pedidosAntes, pedidosNoBanco());
    }

    @Test
    void ct5_produtoInexistenteDa400() throws Exception {
        mockMvc.perform(post("/pedidos").header("Authorization", auth)
                .contentType(MediaType.APPLICATION_JSON)
                .content(pedido("{\"produtoId\":99,\"quantidade\":1}")))
            .andExpect(status().isBadRequest());
    }

    @Test
    void ct6_pedidoESempreDoUsuarioLogado() throws Exception {
        String body = mockMvc.perform(post("/pedidos").header("Authorization", auth)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"cpf\":\"9002\",\"itens\":[{\"produtoId\":3,\"quantidade\":1}]}"))
            .andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();

        JsonNode resp = json.readTree(body);
        String cpf = jdbcTemplate.queryForObject("SELECT cliente_cpf FROM pedidos WHERE id = ?",
            String.class, resp.get("pedidoId").asLong());
        assertEquals("9001", cpf);
    }

    @Test
    void ct7_adminNaoSubmetePedido() throws Exception {
        String admin = login("admin", "admin123");
        mockMvc.perform(post("/pedidos").header("Authorization", admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content(pedido("{\"produtoId\":1,\"quantidade\":1}")))
            .andExpect(status().isForbidden());
    }
}
