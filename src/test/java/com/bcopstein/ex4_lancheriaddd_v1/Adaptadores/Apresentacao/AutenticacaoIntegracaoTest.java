package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

/*
 * Casos de teste - UC12 Entrar no sistema + autenticação das rotas (teste de integração)
 * CT1: cliente do data.sql (huguinho/123) -> 200 com token e perfil CLIENTE
 * CT2: senha errada -> 401; usuário inexistente -> 401
 * CT3: admin/admin123 -> 200 com perfil ADMIN, e com esse token GET /adm/cardapios -> 200
 * CT4: rota de cliente sem token (GET /cardapio/corrente) -> 401; com token inválido -> 401
 * CT5: cliente tentando rota de administrador (GET /adm/cardapios) -> 403
 * CT6: cliente cadastrado pelo UC11 consegue entrar com a senha que cadastrou e acessar o cardápio (UC5)
 * CT7: depois do logout o token deixa de valer -> 401
 */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class AutenticacaoIntegracaoTest {
    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper json = new ObjectMapper();

    private static String credenciais(String usuario, String senha) {
        return "{\"usuario\":\"" + usuario + "\",\"senha\":\"" + senha + "\"}";
    }

    private String token(String usuario, String senha) throws Exception {
        String body = mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(credenciais(usuario, senha)))
            .andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
        return "Bearer " + json.readTree(body).get("token").asText();
    }

    @Test
    void ct1_loginDeCliente() throws Exception {
        mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(credenciais("huguinho", "123")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.token").isNotEmpty())
            .andExpect(jsonPath("$.usuario").value("huguinho"))
            .andExpect(jsonPath("$.perfil").value("CLIENTE"));
    }

    @Test
    void ct2_credenciaisInvalidas() throws Exception {
        mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(credenciais("huguinho", "errada")))
            .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(credenciais("ninguem", "123")))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void ct3_loginDeAdmin() throws Exception {
        mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(credenciais("admin", "admin123")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.perfil").value("ADMIN"));
        mockMvc.perform(get("/adm/cardapios").header("Authorization", token("admin", "admin123")))
            .andExpect(status().isOk());
    }

    @Test
    void ct4_semTokenOuTokenInvalido() throws Exception {
        mockMvc.perform(get("/cardapio/corrente"))
            .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/cardapio/corrente").header("Authorization", "Bearer token-que-nao-existe"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void ct5_clienteNaoAcessaRotaDeAdmin() throws Exception {
        mockMvc.perform(get("/adm/cardapios").header("Authorization", token("huguinho", "123")))
            .andExpect(status().isForbidden());
    }

    @Test
    void ct6_clienteCadastradoNoUC11ConsegueEntrar() throws Exception {
        mockMvc.perform(post("/clientes").contentType(MediaType.APPLICATION_JSON).content("""
                {"usuario":"zezinho","senha":"segredo","nome":"Zezinho Pato","cpf":"9300",
                 "celular":"51999990000","endereco":"Rua D, 4","email":"zezinho@email.com"}
                """))
            .andExpect(status().isCreated());

        mockMvc.perform(get("/cardapio/corrente").header("Authorization", token("zezinho", "segredo")))
            .andExpect(status().isOk());
    }

    @Test
    void ct7_logoutInvalidaOToken() throws Exception {
        String auth = token("luizinho", "123");
        mockMvc.perform(get("/cardapio/corrente").header("Authorization", auth))
            .andExpect(status().isOk());

        mockMvc.perform(post("/auth/logout").header("Authorization", auth))
            .andExpect(status().isNoContent());

        mockMvc.perform(get("/cardapio/corrente").header("Authorization", auth))
            .andExpect(status().isUnauthorized());
    }
}
