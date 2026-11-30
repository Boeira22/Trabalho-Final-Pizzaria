package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JPA;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "clientes")
public class ClienteJPA {
    @Id
    @Column(name = "cpf")
    private String cpf;

    @Column(name = "nome")
    private String nome;

    @Column(name = "celular")
    private String celular;

    @Column(name = "endereco")
    private String endereco;

    @Column(name = "email")
    private String email;

    @Column(name = "usuario")
    private String usuario;

    @Column(name = "senha")
    private String senha;

    protected ClienteJPA() {}

    public ClienteJPA(String cpf, String nome, String celular, String endereco, String email) {
        this(cpf, nome, celular, endereco, email, null, null);
    }

    public ClienteJPA(String cpf, String nome, String celular, String endereco, String email,
                      String usuario, String senha) {
        this.cpf = cpf;
        this.nome = nome;
        this.celular = celular;
        this.endereco = endereco;
        this.email = email;
        this.usuario = usuario;
        this.senha = senha;
    }

    public String getCpf() { return cpf; }
    public String getNome() { return nome; }
    public String getCelular() { return celular; }
    public String getEndereco() { return endereco; }
    public String getEmail() { return email; }
    public String getUsuario() { return usuario; }
    public String getSenha() { return senha; }
}
