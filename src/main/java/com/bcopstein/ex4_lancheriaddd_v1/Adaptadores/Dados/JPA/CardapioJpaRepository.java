package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JPA;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CardapioJpaRepository extends JpaRepository<CardapioJPA, Long> {
    // SELECT ... FROM cardapios WHERE corrente = true (o Spring gera a consulta pelo nome do método)
    Optional<CardapioJPA> findFirstByCorrenteTrue();
}
