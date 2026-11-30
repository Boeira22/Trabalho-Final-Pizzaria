package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao.Seguranca;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Sessao;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.AutenticacaoService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// Roda antes dos controllers (registrado em ConfiguracaoWeb).
// /adm/**                   -> precisa de token de ADMIN
// /cardapio/**, /pedidos/** -> precisa de token de CLIENTE
// Sem token ou token inválido -> 401; perfil errado -> 403.
// A sessão válida fica no atributo "sessao" do request, para o controller saber quem é o usuário logado.
@Component
public class AutenticacaoInterceptor implements HandlerInterceptor {
    public static final String ATRIBUTO_SESSAO = "sessao";

    private final AutenticacaoService autenticacaoService;

    public AutenticacaoInterceptor(AutenticacaoService autenticacaoService) {
        this.autenticacaoService = autenticacaoService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true; // preflight do CORS
        }
        Sessao sessao = autenticacaoService.validar(extraiToken(request.getHeader("Authorization")));
        if (sessao == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Faca login em /auth/login");
            return false;
        }
        Sessao.Perfil exigido = request.getRequestURI().startsWith("/adm") ? Sessao.Perfil.ADMIN : Sessao.Perfil.CLIENTE;
        if (sessao.perfil() != exigido) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Acesso permitido somente para " + exigido);
            return false;
        }
        request.setAttribute(ATRIBUTO_SESSAO, sessao);
        return true;
    }

    // "Bearer abc" -> "abc"
    public static String extraiToken(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) return null;
        return authorization.substring("Bearer ".length()).trim();
    }
}
