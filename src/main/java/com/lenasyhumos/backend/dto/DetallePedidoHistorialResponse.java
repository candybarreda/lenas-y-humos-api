
package com.lenasyhumos.backend.dto;

import java.math.BigDecimal;

public class DetallePedidoHistorialResponse {

    private String nombreProducto;
    private BigDecimal precioUnitario;
    private Integer cantidad;

    public DetallePedidoHistorialResponse(
            String nombreProducto,
            BigDecimal precioUnitario,
            Integer cantidad) {

        this.nombreProducto = nombreProducto;
        this.precioUnitario = precioUnitario;
        this.cantidad = cantidad;
    }

    public String getNombreProducto() {
        return nombreProducto;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public Integer getCantidad() {
        return cantidad;
    }
}
