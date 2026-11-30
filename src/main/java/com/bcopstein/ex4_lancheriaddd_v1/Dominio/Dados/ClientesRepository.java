package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;

public interface  ClientesRepository {

    public Cliente buscarPorCpf(String cpf);

    // UC11 (cadastro) e UC12 (login)
    public Cliente buscarPorUsuario(String usuario); // null se não existe

    public boolean existeCpf(String cpf);

    public boolean existeUsuario(String usuario);

    public void salvar(Cliente cliente);
}
