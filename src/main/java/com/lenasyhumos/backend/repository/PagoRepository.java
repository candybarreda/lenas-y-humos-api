
package com.lenasyhumos.backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.lenasyhumos.backend.entity.Pago;

public interface PagoRepository extends JpaRepository<Pago, Long> {

    Optional<Pago> findByPedidoId(Long pedidoId);

    @Query(
        value = "SELECT * FROM pagos WHERE id = :id FOR UPDATE",
        nativeQuery = true
    )
    Optional<Pago> buscarPorIdConBloqueo(@Param("id") Long id);
}
