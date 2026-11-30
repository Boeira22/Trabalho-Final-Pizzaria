package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JPA;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PedidoJpaRepository extends JpaRepository<PedidoJPA, Long> {
    // SELECT COUNT(*) FROM pedidos WHERE cliente_cpf = ? AND data_hora >= ?
    long countByClienteCpfAndDataHoraGreaterThanEqual(String cpf, LocalDateTime desde);

    // SELECT * FROM pedidos WHERE cliente_cpf = ?  (UC10)
    List<PedidoJPA> findByClienteCpf(String cpf);
}
