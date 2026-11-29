
package com.lenasyhumos.backend.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import com.lenasyhumos.backend.repository.AdministradorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.lenasyhumos.backend.dto.PagoAdminDTO;
import com.lenasyhumos.backend.entity.DetallePedido;
import com.lenasyhumos.backend.entity.Pago;
import com.lenasyhumos.backend.entity.Pedido;
import com.lenasyhumos.backend.repository.DetallePedidoRepository;
import com.lenasyhumos.backend.repository.PagoRepository;
import com.lenasyhumos.backend.repository.PedidoRepository;
import com.lenasyhumos.backend.repository.ProductoRepository;


@Service
public class PagoService {

    private final PagoRepository pagoRepository;
    private final PedidoRepository pedidoRepository;
    private final DetallePedidoRepository detallePedidoRepository;
    private final ProductoRepository productoRepository;
    private final AdministradorRepository administradorRepository;
    
    public PagoService(
            PagoRepository pagoRepository,
            PedidoRepository pedidoRepository,
            DetallePedidoRepository detallePedidoRepository,
            ProductoRepository productoRepository,
            AdministradorRepository administradorRepository) {

        this.pagoRepository = pagoRepository;
        this.pedidoRepository = pedidoRepository;
        this.detallePedidoRepository = detallePedidoRepository;
        this.productoRepository = productoRepository;
        this.administradorRepository = administradorRepository;
    }

    @Transactional
    public Pago registrarPago(
            Long pedidoId,
            String metodo,
            String referenciaOperacion) {

        if (pedidoId == null) {
            throw new IllegalArgumentException(
                    "El ID del pedido es obligatorio.");
        }

        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El pedido no existe."));

        if (pagoRepository.findByPedidoId(pedidoId).isPresent()) {
            throw new IllegalArgumentException(
                    "Este pedido ya tiene un pago registrado.");
        }

        if (!"PENDIENTE".equalsIgnoreCase(pedido.getEstado())) {
            throw new IllegalArgumentException(
                    "Solo se pueden registrar pagos para pedidos pendientes.");
        }

        if (metodo == null || metodo.isBlank()) {
            throw new IllegalArgumentException(
                    "El método de pago es obligatorio.");
        }

        String metodoNormalizado =
                metodo.trim().toUpperCase(Locale.ROOT);

        if (!metodoNormalizado.equals("YAPE")
                && !metodoNormalizado.equals("PLIN")
                && !metodoNormalizado.equals("EFECTIVO")
                && !metodoNormalizado.equals("TRANSFERENCIA")) {

            throw new IllegalArgumentException(
                    "Método no válido. Usa YAPE, PLIN, EFECTIVO o TRANSFERENCIA.");
        }

        Pago pago = new Pago();
        pago.setPedidoId(pedidoId);
        pago.setMetodo(metodoNormalizado);
        pago.setEstado("PENDIENTE");

        if (referenciaOperacion != null
                && !referenciaOperacion.isBlank()) {

            String referencia = referenciaOperacion.trim();

            if (referencia.length() > 150) {
                throw new IllegalArgumentException(
                        "La referencia no puede superar 150 caracteres.");
            }

            pago.setReferenciaOperacion(referencia);
        }

        return pagoRepository.save(pago);
    }

    @Transactional
    public Pago verificarPago(
            Long pagoId,
            Long administradorId,
            String observacion) {

        if (pagoId == null) {
            throw new IllegalArgumentException(
                    "El ID del pago es obligatorio.");
        }

        if (administradorId == null) {
            throw new IllegalArgumentException(
                    "El ID del administrador es obligatorio.");
        }

        if (observacion != null && observacion.length() > 500) {
            throw new IllegalArgumentException(
                    "La observación no puede superar 500 caracteres.");
        }

        // Bloqueamos el pago para evitar verificaciones simultáneas.
        Pago pago = pagoRepository.buscarPorIdConBloqueo(pagoId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El pago no existe."));

        if (!"PENDIENTE".equalsIgnoreCase(pago.getEstado())) {
            throw new IllegalArgumentException(
                    "El pago ya fue procesado.");
        }

        // Bloqueamos también el pedido asociado.
        Pedido pedido = pedidoRepository
                .buscarPorIdConBloqueo(pago.getPedidoId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "El pedido asociado no existe."));

        if (!"PENDIENTE".equalsIgnoreCase(pedido.getEstado())) {
            throw new IllegalArgumentException(
                    "El pedido ya no está pendiente.");
        }

        // Evitamos descontar el inventario más de una vez.
        if (pedido.isStockDescontado()) {
            throw new IllegalArgumentException(
                    "El stock de este pedido ya fue descontado.");
        }

        // Obtenemos los productos incluidos en el pedido.
        List<DetallePedido> detalles =
                detallePedidoRepository.findByPedidoId(pedido.getId());

        if (detalles.isEmpty()) {
            throw new IllegalArgumentException(
                    "El pedido no tiene productos registrados.");
        }

        // Descontamos las cantidades de cada producto.
        for (DetallePedido detalle : detalles) {

            Long productoId;

            try {
                productoId = Long.parseLong(
                        detalle.getProductoFirebaseId());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(
                        "El ID del producto no es válido: "
                                + detalle.getProductoFirebaseId());
            }

            int filasActualizadas = productoRepository.descontarStock(
                    productoId,
                    detalle.getCantidad());

            if (filasActualizadas == 0) {
                throw new IllegalArgumentException(
                        "No hay stock suficiente para el producto: "
                                + detalle.getNombreProducto());
            }
        }

        // Registramos que el inventario ya fue descontado.
        pedido.setStockDescontado(true);
        pedido.setEstado("CONFIRMADO");

        // Confirmamos el pago.
        pago.setEstado("VERIFICADO");
        pago.setVerificadoPor(administradorId);
        pago.setVerificadoEn(LocalDateTime.now());
        pago.setObservacionVerificacion(observacion);

        pedidoRepository.save(pedido);
        pagoRepository.save(pago);

        return pago;
    }
    
    @Transactional
    public Pago rechazarPago(
            Long pagoId,
            Long administradorId,
            String observacion) {

        if (pagoId == null) {
            throw new IllegalArgumentException(
                    "El ID del pago es obligatorio.");
        }

        if (administradorId == null) {
            throw new IllegalArgumentException(
                    "El ID del administrador es obligatorio.");
        }

        if (observacion == null || observacion.isBlank()) {
            throw new IllegalArgumentException(
                    "Debes indicar el motivo del rechazo.");
        }

        if (observacion.trim().length() > 500) {
            throw new IllegalArgumentException(
                    "La observación no puede superar 500 caracteres.");
        }

        Pago pago = pagoRepository.buscarPorIdConBloqueo(pagoId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El pago no existe."));

        if (!"PENDIENTE".equalsIgnoreCase(pago.getEstado())) {
            throw new IllegalArgumentException(
                    "El pago ya fue procesado.");
        }

        pago.setEstado("RECHAZADO");
        pago.setVerificadoPor(administradorId);
        pago.setVerificadoEn(LocalDateTime.now());
        pago.setObservacionVerificacion(observacion.trim());

        return pagoRepository.save(pago);
    }
    
    @Transactional(readOnly = true)
    public List<Pago> listarPagos() {
        return pagoRepository.findAll();
    }

	@Transactional(readOnly = true)
	public List<PagoAdminDTO> listarPagosAdmin() {
	
	    List<Pago> pagos = pagoRepository.findAll();
	
	    return pagos.stream().map(pago -> {
	
	        Pedido pedido = pedidoRepository.findById(pago.getPedidoId())
	                .orElse(null);
	
	        PagoAdminDTO dto = new PagoAdminDTO();
	
	        dto.setId(pago.getId());
	        dto.setPedidoId(pago.getPedidoId());
	        dto.setMetodo(pago.getMetodo());
	        dto.setReferenciaOperacion(pago.getReferenciaOperacion());
	        dto.setEstado(pago.getEstado());
	        dto.setCreadoEn(pago.getCreadoEn());
	        dto.setVerificadoEn(pago.getVerificadoEn());
	      
	        
	        if (pago.getVerificadoPor() != null) {
	            administradorRepository.findById(pago.getVerificadoPor())
	                    .ifPresent(administrador ->
	                            dto.setVerificadoPor(administrador.getNombre()));
	            				dto.setObservacionVerificacion(
	            						pago.getObservacionVerificacion()
	            );
	        }
	        if (pedido != null) {
	            dto.setNumeroPedido(pedido.getNumeroPedido());
	            dto.setNombreCliente(pedido.getNombreCliente());
	            dto.setTelefonoCliente(pedido.getTelefonoCliente());
	            dto.setTotalPedido(pedido.getTotal());
	        }
	
	        return dto;
	
	    }).toList();
	}

    @Transactional(readOnly = true)
    public Pago buscarPago(Long pagoId) {

        if (pagoId == null) {
            throw new IllegalArgumentException(
                    "El ID del pago es obligatorio.");
        }

        return pagoRepository.findById(pagoId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El pago no existe."));
    }
}
