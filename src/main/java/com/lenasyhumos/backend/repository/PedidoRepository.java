

package com.lenasyhumos.backend.repository;

import java.util.Optional;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.lenasyhumos.backend.entity.Pedido;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    Optional<Pedido> findByClaveIdempotencia(String claveIdempotencia);

    List<Pedido> findByUsuarioIdOrderByCreadoEnDesc(Long usuarioId);

    List<Pedido> findAllByOrderByCreadoEnDesc();

    boolean existsByNumeroPedido(String numeroPedido);

    @Query(
        value = "SELECT * FROM pedidos WHERE id = :id FOR UPDATE",
        nativeQuery = true
    )
    Optional<Pedido> buscarPorIdConBloqueo(@Param("id") Long id);
}
	