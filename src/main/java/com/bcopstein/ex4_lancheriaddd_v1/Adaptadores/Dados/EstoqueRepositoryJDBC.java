package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.EstoqueRepository;

@Repository
public class EstoqueRepositoryJDBC implements EstoqueRepository {
    private JdbcTemplate jdbcTemplate;

    public EstoqueRepositoryJDBC(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public int quantidadeDisponivel(long ingredienteId) {
        String sql = "SELECT quantidade FROM itensEstoque WHERE ingrediente_id = ?";
        List<Integer> qtds = jdbcTemplate.queryForList(sql, Integer.class, ingredienteId);
        return qtds.isEmpty() ? 0 : qtds.getFirst(); // sem linha no estoque = 0 porções
    }

    @Override
    public void atualizaQuantidade(long ingredienteId, int novaQuantidade) {
        String sql = "UPDATE itensEstoque SET quantidade = ? WHERE ingrediente_id = ?";
        jdbcTemplate.update(sql, novaQuantidade, ingredienteId);
    }
}
