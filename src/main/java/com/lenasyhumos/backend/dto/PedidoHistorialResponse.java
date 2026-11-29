
package com.lenasyhumos.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class PedidoHistorialResponse {

    private String numeroPedido;
    private LocalDateTime fecha;
    private String tipoEntrega;
    private String nombreZona;
    private String direccion;
    private BigDecimal subtotal;
    private BigDecimal tarifaDelivery;
    private BigDecimal descuento;
    private BigDecimal total;
    private String estado;
    private List<DetallePedidoHistorialResponse> productos;

    public PedidoHistorialResponse(
            String numeroPedido,
            LocalDateTime fecha,
            String tipoEntrega,
            String nombreZona,
            String direccion,
            BigDecimal subtotal,
            BigDecimal tarifaDelivery,
            BigDecimal descuento,
            BigDecimal total,
            String estado,
            List<DetallePedidoHistorialResponse> productos) {

        this.numeroPedido = numeroPedido;
        this.fecha = fecha;
        this.tipoEntrega = tipoEntrega;
        this.nombreZona = nombreZona;
        this.direccion = direccion;
        this.subtotal = subtotal;
        this.tarifaDelivery = tarifaDelivery;
        this.descuento = descuento;
        this.total = total;
        this.estado = estado;
        this.productos = productos;
    }

    public String getNumeroPedido() {
        return numeroPedido;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public String getTipoEntrega() {
        return tipoEntrega;
    }

    public String getNombreZona() {
        return nombreZona;
    }

    public String getDireccion() {
        return direccion;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public BigDecimal getTarifaDelivery() {
        return tarifaDelivery;
    }

    public BigDecimal getDescuento() {
        return descuento;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public String getEstado() {
        return estado;
    }

    public List<DetallePedidoHistorialResponse> getProductos() {
        return productos;
    }
}
