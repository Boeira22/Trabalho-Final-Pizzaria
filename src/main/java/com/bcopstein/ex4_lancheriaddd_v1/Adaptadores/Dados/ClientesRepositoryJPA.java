package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JPA.ClienteJPA;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JPA.ClienteJpaRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JPA.MapeadorJPA;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.ClientesRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;

@Repository
@Transactional(readOnly = true)
public class ClientesRepositoryJPA implements ClientesRepository {
    private final ClienteJpaRepository clienteJpa;

    public ClientesRepositoryJPA(ClienteJpaRepository clienteJpa) {
        this.clienteJpa = clienteJpa;
    }

    @Override
    public Cliente buscarPorCpf(String cpf) {
        return clienteJpa.findById(cpf).map(MapeadorJPA::cliente).orElse(null); // cliente não encontrado = null
    }

    @Override
    public Cliente buscarPorUsuario(String usuario) {
        return clienteJpa.findByUsuario(usuario).map(MapeadorJPA::cliente).orElse(null);
    }

    @Override
    public boolean existeCpf(String cpf) {
        return clienteJpa.existsById(cpf);
    }

    @Override
    public boolean existeUsuario(String usuario) {
        return clienteJpa.existsByUsuario(usuario);
    }

    @Override
    @Transactional // grava no banco: sem readOnly
    public void salvar(Cliente cliente) {
        clienteJpa.save(new ClienteJPA(cliente.getCpf(), cliente.getNome(), cliente.getCelular(),
            cliente.getEndereco(), cliente.getEmail(), cliente.getUsuario(), cliente.getSenha()));
    }
}
