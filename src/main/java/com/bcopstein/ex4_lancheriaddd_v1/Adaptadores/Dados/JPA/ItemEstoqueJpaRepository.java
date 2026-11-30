package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JPA;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemEstoqueJpaRepository extends JpaRepository<ItemEstoqueJPA, Long> {
    // SELECT ... FROM itensEstoque WHERE ingrediente_id = ?
    Optional<ItemEstoqueJPA> findByIngredienteId(Long ingredienteId);
}
