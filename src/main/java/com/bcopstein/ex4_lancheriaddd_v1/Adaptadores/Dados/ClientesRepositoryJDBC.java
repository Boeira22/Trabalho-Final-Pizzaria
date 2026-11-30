package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
import java.util.List;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.ClientesRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;

@Repository 
public class ClientesRepositoryJDBC implements ClientesRepository {
    private JdbcTemplate jdbcTemplate;

    public ClientesRepositoryJDBC(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Cliente buscarPorCpf(String cpf) {
        String sql = "SELECT cpf, nome, celular, endereco, email FROM clientes WHERE cpf = ?";
        List<Cliente> lista = jdbcTemplate.query(sql,
            (rs, rowNum) -> new Cliente(rs.getString("cpf"), rs.getString("nome"), 
            rs.getString("celular"), rs.getString("endereco"), rs.getString("email")), cpf);
        return lista.isEmpty() ? null : lista.getFirst(); // cliente não encontrado = null
    }
    
}
