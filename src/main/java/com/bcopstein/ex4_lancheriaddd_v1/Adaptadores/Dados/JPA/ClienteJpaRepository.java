package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JPA;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

// A chave primária do cliente é o CPF (String)
public interface ClienteJpaRepository extends JpaRepository<ClienteJPA, String> {
    // SELECT COUNT(*) > 0 FROM clientes WHERE usuario = ?
    boolean existsByUsuario(String usuario);

    // SELECT * FROM clientes WHERE usuario = ?  (para o login do UC12)
    Optional<ClienteJPA> findByUsuario(String usuario);
}
