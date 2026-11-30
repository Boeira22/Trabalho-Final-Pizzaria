package com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Responses;

// Dados do cliente devolvidos pela API (sem a senha)
public record ClienteResponse(String usuario, String nome, String cpf,
                              String celular, String endereco, String email) {}
