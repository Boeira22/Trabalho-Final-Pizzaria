package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

/*
 * Casos de teste - POST /clientes (UC11, teste de integração até o banco H2)
 * CT1: cliente novo -> 201, resposta sem o campo senha, e no banco a senha é um hash BCrypt ($2a$...)
 * CT2: mesmo cliente de novo -> 409
 * CT3: CPF de um cliente já existente no data.sql (9001) -> 409
 * CT4: sem o campo nome -> 400
 */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class CadastroClienteIntegracaoTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static final String NOVO = """
        {"usuario":"lucas","senha":"123","nome":"Lucas","cpf":"9100",
         "celular":"51999990000","endereco":"Rua A, 1","email":"lucas@email.com"}
        """;

    @Test
    void ct1ect2_cadastraEDepoisRecusaRepetido() throws Exception {
        mockMvc.perform(post("/clientes").contentType(MediaType.APPLICATION_JSON).content(NOVO))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.cpf").value("9100"))
            .andExpect(jsonPath("$.senha").doesNotExist());

        String senhaNoBanco = jdbcTemplate.queryForObject(
            "SELECT senha FROM clientes WHERE cpf = '9100'", String.class);
        assertTrue(senhaNoBanco.startsWith("$2a$"));

        mockMvc.perform(post("/clientes").contentType(MediaType.APPLICATION_JSON).content(NOVO))
            .andExpect(status().isConflict());
    }

    @Test
    void ct3_cpfJaExistente() throws Exception {
        String json = """
            {"usuario":"outro","senha":"123","nome":"Outro","cpf":"9001",
             "celular":"51999990000","endereco":"Rua B, 2","email":"outro@email.com"}
            """;
        mockMvc.perform(post("/clientes").contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isConflict());
    }

    @Test
    void ct4_semNome() throws Exception {
        String json = """
            {"usuario":"semnome","senha":"123","cpf":"9200",
             "celular":"51999990000","endereco":"Rua C, 3","email":"sem@email.com"}
            """;
        mockMvc.perform(post("/clientes").contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isBadRequest());
    }
}
