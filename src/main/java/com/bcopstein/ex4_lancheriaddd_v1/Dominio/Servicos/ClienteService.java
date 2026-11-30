package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.ClientesRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Excecoes.ClienteJaCadastradoException;

@Service
public class ClienteService {
    private final ClientesRepository clientesRepository;
    private final PasswordEncoder passwordEncoder;

    public ClienteService(ClientesRepository clientesRepository, PasswordEncoder passwordEncoder) {
        this.clientesRepository = clientesRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // UC11. Regras: todos os campos obrigatórios (400), CPF e usuário únicos (409), senha criptografada
    public Cliente cadastrar(String usuario, String senha, String nome, String cpf,
                             String celular, String endereco, String email) {
        Map<String, String> campos = new LinkedHashMap<>();
        campos.put("usuario", usuario);
        campos.put("senha", senha);
        campos.put("nome", nome);
        campos.put("cpf", cpf);
        campos.put("celular", celular);
        campos.put("endereco", endereco);
        campos.put("email", email);
        for (Map.Entry<String, String> campo : campos.entrySet()) {
            if (campo.getValue() == null || campo.getValue().isBlank()) {
                throw new IllegalArgumentException("Campo obrigatório: " + campo.getKey());
            }
        }

        if (clientesRepository.existeCpf(cpf)) {
            throw new ClienteJaCadastradoException("CPF já cadastrado: " + cpf);
        }
        if (clientesRepository.existeUsuario(usuario)) {
            throw new ClienteJaCadastradoException("Usuário já cadastrado: " + usuario);
        }

        String senhaCriptografada = passwordEncoder.encode(senha);
        Cliente cliente = new Cliente(cpf, nome, celular, endereco, email, usuario, senhaCriptografada);
        clientesRepository.salvar(cliente);
        return cliente;
    }
}
