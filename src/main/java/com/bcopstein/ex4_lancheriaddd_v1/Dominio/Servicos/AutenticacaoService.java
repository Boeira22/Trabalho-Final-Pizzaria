package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.ClientesRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.SessoesRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Sessao;

// UC12: autenticação. Clientes vêm do banco (senha em BCrypt, cadastrada no UC11);
// o administrador vem da configuração (application.yaml / variáveis ADMIN_USUARIO e ADMIN_SENHA_HASH).
@Service
public class AutenticacaoService {
    private final ClientesRepository clientesRepository;
    private final SessoesRepository sessoesRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminUsuario;
    private final String adminSenhaHash;

    public AutenticacaoService(ClientesRepository clientesRepository, SessoesRepository sessoesRepository,
            PasswordEncoder passwordEncoder,
            @Value("${application.admin.usuario}") String adminUsuario,
            @Value("${application.admin.senha-hash}") String adminSenhaHash) {
        this.clientesRepository = clientesRepository;
        this.sessoesRepository = sessoesRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminUsuario = adminUsuario;
        this.adminSenhaHash = adminSenhaHash;
    }

    // Devolve a sessão aberta, ou null se usuário/senha não conferem
    public Sessao entrar(String usuario, String senha) {
        if (usuario == null || usuario.isBlank() || senha == null || senha.isBlank()) {
            return null;
        }
        if (usuario.equals(adminUsuario)) {
            if (!passwordEncoder.matches(senha, adminSenhaHash)) return null;
            return abreSessao(usuario, null, Sessao.Perfil.ADMIN);
        }
        Cliente cliente = clientesRepository.buscarPorUsuario(usuario);
        if (cliente == null || cliente.getSenha() == null || !passwordEncoder.matches(senha, cliente.getSenha())) {
            return null;
        }
        return abreSessao(usuario, cliente.getCpf(), Sessao.Perfil.CLIENTE);
    }

    // Sessão do token, ou null se o token é inválido
    public Sessao validar(String token) {
        return sessoesRepository.buscarPorToken(token);
    }

    public void sair(String token) {
        sessoesRepository.remover(token);
    }

    private Sessao abreSessao(String usuario, String cpf, Sessao.Perfil perfil) {
        Sessao sessao = new Sessao(UUID.randomUUID().toString(), usuario, cpf, perfil);
        sessoesRepository.salvar(sessao);
        return sessao;
    }
}
