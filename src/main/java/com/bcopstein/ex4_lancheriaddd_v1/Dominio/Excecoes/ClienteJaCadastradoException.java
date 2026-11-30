package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Excecoes;

// CPF ou usuário já cadastrado (o controller transforma em 409)
public class ClienteJaCadastradoException extends RuntimeException {
    public ClienteJaCadastradoException(String mensagem) {
        super(mensagem);
    }
}
