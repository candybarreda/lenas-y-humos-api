
package com.lenasyhumos.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PagoAdminDTO {

    private Long id;
    private Long pedidoId;
    private String numeroPedido;
    private String nombreCliente;
    private String telefonoCliente;
    private BigDecimal totalPedido;
    private String metodo;
    private String referenciaOperacion;
    private String estado;
    private LocalDateTime creadoEn;
    private LocalDateTime verificadoEn;
    private String verificadoPor;
    private String observacionVerificacion;
    public PagoAdminDTO() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getPedidoId() {
        return pedidoId;
    }

    public void setPedidoId(Long pedidoId) {
        this.pedidoId = pedidoId;
    }

    public String getNumeroPedido() {
        return numeroPedido;
    }

    public void setNumeroPedido(String numeroPedido) {
        this.numeroPedido = numeroPedido;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }

    public String getTelefonoCliente() {
        return telefonoCliente;
    }

    public void setTelefonoCliente(String telefonoCliente) {
        this.telefonoCliente = telefonoCliente;
    }

    public BigDecimal getTotalPedido() {
        return totalPedido;
    }

    public void setTotalPedido(BigDecimal totalPedido) {
        this.totalPedido = totalPedido;
    }

    public String getMetodo() {
        return metodo;
    }

    public void setMetodo(String metodo) {
        this.metodo = metodo;
    }

    public String getReferenciaOperacion() {
        return referenciaOperacion;
    }

    public void setReferenciaOperacion(String referenciaOperacion) {
        this.referenciaOperacion = referenciaOperacion;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public LocalDateTime getCreadoEn() {
        return creadoEn;
    }

    public void setCreadoEn(LocalDateTime creadoEn) {
        this.creadoEn = creadoEn;
    }

    public LocalDateTime getVerificadoEn() {
        return verificadoEn;
    }
    
    public void setVerificadoEn(LocalDateTime verificadoEn) {
        this.verificadoEn = verificadoEn;
    }
    
    
    public String getVerificadoPor() {
        return verificadoPor;
    }

    public void setVerificadoPor(String verificadoPor) {
        this.verificadoPor = verificadoPor;
    }
    public String getObservacionVerificacion() {
        return observacionVerificacion;
    }

    public void setObservacionVerificacion(String observacionVerificacion) {
        this.observacionVerificacion = observacionVerificacion;
    }
}
