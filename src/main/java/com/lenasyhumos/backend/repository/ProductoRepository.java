
package com.lenasyhumos.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.lenasyhumos.backend.entity.Producto;

public interface ProductoRepository
        extends JpaRepository<Producto, Long> {

    @Modifying
    @Query("""
        UPDATE Producto p
        SET p.stock = p.stock - :cantidad
        WHERE p.id = :productoId
        AND p.stock >= :cantidad
    """)
    int descontarStock(
            @Param("productoId") Long productoId,
            @Param("cantidad") Integer cantidad);
}
