package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades;

// Sessão de um usuário autenticado (UC12). O token vai no header "Authorization: Bearer <token>".
// cpf é null quando o usuário é o administrador.
public record Sessao(String token, String usuario, String cpf, Perfil perfil) {
    public enum Perfil { ADMIN, CLIENTE }
}
