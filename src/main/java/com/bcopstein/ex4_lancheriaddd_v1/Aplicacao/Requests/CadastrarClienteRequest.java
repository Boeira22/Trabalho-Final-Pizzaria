package com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Requests;

public record CadastrarClienteRequest(String usuario, String senha, String nome, String cpf,
                                      String celular, String endereco, String email) {}
