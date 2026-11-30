package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JPA;

import org.springframework.data.jpa.repository.JpaRepository;

// A chave primária do cliente é o CPF (String)
public interface ClienteJpaRepository extends JpaRepository<ClienteJPA, String> {
}
