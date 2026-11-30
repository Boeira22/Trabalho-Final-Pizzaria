package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades;

public class Cliente {
    private String cpf;
    private String nome;
    private String celular;
    private String endereco;
    private String email;
    private String usuario;
    private String senha; // sempre o hash BCrypt, nunca a senha em texto puro

    public Cliente(String cpf, String nome, String celular, String endereco, String email,
                   String usuario, String senha) {
        this.cpf = cpf;
        this.nome = nome;
        this.celular = celular;
        this.endereco = endereco;
        this.email = email;
        this.usuario = usuario;
        this.senha = senha;
    }

    // Construtor sem usuário/senha (clientes de teste e código antigo continuam funcionando)
    public Cliente(String cpf, String nome, String celular, String endereco, String email) {
        this(cpf, nome, celular, endereco, email, null, null);
    }

    public String getCpf() { return cpf; }
    public String getNome() { return nome; }
    public String getCelular() { return celular; }
    public String getEndereco() { return endereco; }
    public String getEmail() { return email; }
    public String getUsuario() { return usuario; }
    public String getSenha() { return senha; }
}
