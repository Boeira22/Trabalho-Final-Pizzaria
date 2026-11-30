package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.ClientesRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Excecoes.ClienteJaCadastradoException;

/*
 * Casos de teste - ClienteService (UC11 - cadastro)
 * CT1: dados completos e novos -> salva o cliente com a senha criptografada (BCrypt), nunca em texto puro
 * CT2: CPF já cadastrado -> ClienteJaCadastradoException e não salva
 * CT3: usuário já cadastrado -> ClienteJaCadastradoException e não salva
 * CT4: campo obrigatório vazio (nome) -> IllegalArgumentException e não salva
 * CT5: campo obrigatório nulo (senha) -> IllegalArgumentException e não salva
 */
class ClienteServiceTest {
    private ClientesRepository repo;
    private PasswordEncoder encoder;
    private ClienteService service;

    @BeforeEach
    void setUp() {
        repo = mock(ClientesRepository.class);
        encoder = new BCryptPasswordEncoder();
        service = new ClienteService(repo, encoder);
    }

    private Cliente cadastraLucas(String nome, String senha) {
        return service.cadastrar("lucas", senha, nome, "9100", "51999990000", "Rua A, 1", "lucas@email.com");
    }

    @Test
    void ct1_salvaComSenhaCriptografada() {
        cadastraLucas("Lucas", "123");

        ArgumentCaptor<Cliente> salvo = ArgumentCaptor.forClass(Cliente.class);
        verify(repo).salvar(salvo.capture());
        assertEquals("9100", salvo.getValue().getCpf());
        assertEquals("lucas", salvo.getValue().getUsuario());
        assertNotEquals("123", salvo.getValue().getSenha());
        assertTrue(encoder.matches("123", salvo.getValue().getSenha()));
    }

    @Test
    void ct2_cpfRepetido() {
        when(repo.existeCpf("9100")).thenReturn(true);
        assertThrows(ClienteJaCadastradoException.class, () -> cadastraLucas("Lucas", "123"));
        verify(repo, never()).salvar(any());
    }

    @Test
    void ct3_usuarioRepetido() {
        when(repo.existeUsuario("lucas")).thenReturn(true);
        assertThrows(ClienteJaCadastradoException.class, () -> cadastraLucas("Lucas", "123"));
        verify(repo, never()).salvar(any());
    }

    @Test
    void ct4_nomeVazio() {
        assertThrows(IllegalArgumentException.class, () -> cadastraLucas("  ", "123"));
        verify(repo, never()).salvar(any());
    }

    @Test
    void ct5_senhaNula() {
        assertThrows(IllegalArgumentException.class, () -> cadastraLucas("Lucas", null));
        verify(repo, never()).salvar(any());
    }
}
