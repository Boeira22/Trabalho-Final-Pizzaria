package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao.Seguranca.AutenticacaoInterceptor;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.EntrarNoSistemaUC;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Requests.LoginRequest;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Responses.LoginResponse;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.AutenticacaoService;

@RestController
@RequestMapping("/auth")
public class AutenticacaoController {
    private final EntrarNoSistemaUC entrarNoSistemaUC;
    private final AutenticacaoService autenticacaoService;

    public AutenticacaoController(EntrarNoSistemaUC entrarNoSistemaUC, AutenticacaoService autenticacaoService) {
        this.entrarNoSistemaUC = entrarNoSistemaUC;
        this.autenticacaoService = autenticacaoService;
    }

    // UC12: POST /auth/login {"usuario":"huguinho","senha":"123"} -> 200 {token, usuario, perfil} / 401
    @PostMapping("/login")
    @CrossOrigin("*")
    public ResponseEntity<?> entrar(@RequestBody LoginRequest request) {
        LoginResponse resp = entrarNoSistemaUC.run(request);
        if (resp == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Usuario ou senha invalidos"); // 401
        }
        return ResponseEntity.ok(resp); // 200
    }

    // POST /auth/logout (header Authorization: Bearer <token>) -> 204
    @PostMapping("/logout")
    @CrossOrigin("*")
    public ResponseEntity<Void> sair(@RequestHeader(value = "Authorization", required = false) String authorization) {
        autenticacaoService.sair(AutenticacaoInterceptor.extraiToken(authorization));
        return ResponseEntity.noContent().build();
    }
}
