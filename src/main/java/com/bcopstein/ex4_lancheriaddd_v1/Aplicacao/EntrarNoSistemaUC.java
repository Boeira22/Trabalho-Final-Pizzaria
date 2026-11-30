package com.bcopstein.ex4_lancheriaddd_v1.Aplicacao;

import org.springframework.stereotype.Component;

import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Requests.LoginRequest;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Responses.LoginResponse;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Sessao;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.AutenticacaoService;

// UC12: Entrar no sistema
@Component
public class EntrarNoSistemaUC {
    private final AutenticacaoService autenticacaoService;

    public EntrarNoSistemaUC(AutenticacaoService autenticacaoService) {
        this.autenticacaoService = autenticacaoService;
    }

    // null quando as credenciais são inválidas
    public LoginResponse run(LoginRequest request) {
        Sessao sessao = autenticacaoService.entrar(request.usuario(), request.senha());
        if (sessao == null) return null;
        return new LoginResponse(sessao.token(), sessao.usuario(), sessao.perfil().name());
    }
}
