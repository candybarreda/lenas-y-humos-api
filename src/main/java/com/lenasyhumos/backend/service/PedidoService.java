
package com.lenasyhumos.backend.service;

import java.math.BigDecimal;
import java.util.UUID;
import com.lenasyhumos.backend.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.lenasyhumos.backend.dto.PedidoConfirmacionResponse;
import com.lenasyhumos.backend.dto.CrearPedidoRequest;
import com.lenasyhumos.backend.dto.CrearPedidoRequest.ItemPedidoRequest;
import com.lenasyhumos.backend.entity.DetallePedido;
import com.lenasyhumos.backend.entity.Pedido;
import com.lenasyhumos.backend.entity.Producto;
import com.lenasyhumos.backend.entity.ZonaDelivery;
import com.lenasyhumos.backend.repository.DetallePedidoRepository;
import com.lenasyhumos.backend.repository.PedidoRepository;
import com.lenasyhumos.backend.repository.ProductoRepository;
import com.lenasyhumos.backend.repository.ZonaDeliveryRepository;
import java.util.List;
import java.util.ArrayList;
import com.lenasyhumos.backend.dto.PedidoAdminResponse;
import com.lenasyhumos.backend.repository.PagoRepository;
import com.lenasyhumos.backend.usuario.Usuario;


@Service
public class PedidoService {
	private final UsuarioRepository usuarioRepository;
    private final PedidoRepository pedidoRepository;
    private final DetallePedidoRepository detallePedidoRepository;
    private final ProductoRepository productoRepository;
    private final ZonaDeliveryRepository zonaDeliveryRepository;
    private final PagoRepository pagoRepository;
    
    public PedidoService(
            PedidoRepository pedidoRepository,
            DetallePedidoRepository detallePedidoRepository,
            ProductoRepository productoRepository,
            ZonaDeliveryRepository zonaDeliveryRepository,
            PagoRepository pagoRepository,
            UsuarioRepository usuarioRepository) {
    		
        this.pedidoRepository = pedidoRepository;
        this.detallePedidoRepository = detallePedidoRepository;
        this.productoRepository = productoRepository;
        this.zonaDeliveryRepository = zonaDeliveryRepository;
        this.usuarioRepository = usuarioRepository;
        this.pagoRepository = pagoRepository;
    }

    @Transactional
    public PedidoConfirmacionResponse crearPedido(
            CrearPedidoRequest request,
            String emailCliente) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "La solicitud del pedido es obligatoria.");
        }

        validarTexto(request.getNombreCliente(), "El nombre del cliente");
        validarTexto(request.getTelefonoCliente(), "El teléfono del cliente");

        if (request.getProductos() == null
                || request.getProductos().isEmpty()) {
            throw new IllegalArgumentException(
                    "El pedido debe contener al menos un producto.");
        }

        String clave = request.getClaveIdempotencia();

        if (clave == null || clave.isBlank() || clave.length() > 100) {
            throw new IllegalArgumentException(
                    "La clave de idempotencia es obligatoria y debe tener máximo 100 caracteres.");
        }

        // Si ya se procesó esta clave, no volvemos a crear el pedido.
        var pedidoExistente =
                pedidoRepository.findByClaveIdempotencia(clave);

        if (pedidoExistente.isPresent()) {
            Pedido existente = pedidoExistente.get();

            var detalles = detallePedidoRepository.findByPedidoId(
                existente.getId()
            );

            return new PedidoConfirmacionResponse(
                existente,
                detalles
            );
        }

        String tipoEntrega = request.getTipoEntrega();

        if (tipoEntrega == null) {
            throw new IllegalArgumentException(
                    "Debes seleccionar un tipo de entrega.");
        }

        tipoEntrega = tipoEntrega.trim().toUpperCase();

        BigDecimal tarifaDelivery = BigDecimal.ZERO;
        Long zonaId = null;
        String nombreZona = null;

        if ("DELIVERY".equals(tipoEntrega)) {

            if (request.getZonaDeliveryId() == null) {
                throw new IllegalArgumentException(
                        "Debes seleccionar una zona de delivery.");
            }

            ZonaDelivery zona = zonaDeliveryRepository
                    .findById(request.getZonaDeliveryId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "La zona de delivery no existe."));

            if (!zona.isHabilitada()) {
                throw new IllegalArgumentException(
                        "La zona seleccionada no está habilitada.");
            }

            validarTexto(request.getDireccion(), "La dirección");

            zonaId = zona.getId();
            nombreZona = zona.getNombre();
            tarifaDelivery = zona.getTarifa();

        } else if (!"RECOJO".equals(tipoEntrega)) {

            throw new IllegalArgumentException(
                    "El tipo de entrega debe ser DELIVERY o RECOJO.");
        }

        BigDecimal subtotal = BigDecimal.ZERO;
        Pedido pedido = new Pedido();

        // Asociar el pedido con el cliente si inició sesión.
        if (emailCliente != null && !emailCliente.isBlank()) {

            var usuario = usuarioRepository.findByEmail(emailCliente)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "No se encontró la cuenta del cliente."));

            if (!Boolean.TRUE.equals(usuario.getActivo())) {
                throw new IllegalArgumentException(
                        "La cuenta del cliente está desactivada.");
            }

            pedido.setUsuarioId(usuario.getId());
        }

        pedido.setNumeroPedido(
                "LH-" + UUID.randomUUID().toString()
                        .replace("-", "").substring(0, 20).toUpperCase());

        pedido.setClaveIdempotencia(clave);
        pedido.setNombreCliente(request.getNombreCliente().trim());
        pedido.setTelefonoCliente(request.getTelefonoCliente().trim());
        pedido.setTipoEntrega(tipoEntrega);
        pedido.setZonaDeliveryId(zonaId);
        pedido.setNombreZona(nombreZona);

        pedido.setDireccion(
                "DELIVERY".equals(tipoEntrega)
                        ? request.getDireccion().trim()
                        : null);

        pedido.setReferenciaDireccion(
                "DELIVERY".equals(tipoEntrega)
                        ? request.getReferenciaDireccion()
                        : null);

        pedido.setObservaciones(request.getObservaciones());
        pedido.setTarifaDelivery(tarifaDelivery);
        pedido.setDescuento(BigDecimal.ZERO);
        pedido.setEstado("PENDIENTE");

        // Validar productos y calcular los importes usando MySQL.
        for (ItemPedidoRequest item : request.getProductos()) {

            if (item == null || item.getProductoId() == null) {
                throw new IllegalArgumentException(
                        "Cada artículo debe tener un ID de producto.");
            }

            if (item.getCantidad() == null
                    || item.getCantidad() <= 0) {
                throw new IllegalArgumentException(
                        "La cantidad de cada producto debe ser mayor que cero.");
            }

            Producto producto = productoRepository
                    .findById(item.getProductoId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "No existe el producto con ID "
                                    + item.getProductoId() + "."));

            if (!producto.isDisponible()) {
                throw new IllegalArgumentException(
                        "El producto " + producto.getNombre()
                                + " no está disponible.");
            }

            BigDecimal precio = producto.getPrecio();

            BigDecimal subtotalLinea = precio.multiply(
                    BigDecimal.valueOf(item.getCantidad()));

            subtotal = subtotal.add(subtotalLinea);
        }

        pedido.setSubtotal(subtotal);

        BigDecimal total = subtotal
                .add(tarifaDelivery)
                .subtract(BigDecimal.ZERO);

        pedido.setTotal(total);

        // Primero guardamos el pedido para obtener su ID.
        Pedido pedidoGuardado = pedidoRepository.saveAndFlush(pedido);

        // Después guardamos cada detalle con el precio actual de MySQL.
        for (ItemPedidoRequest item : request.getProductos()) {

            Producto producto = productoRepository
                    .findById(item.getProductoId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "El producto ya no existe."));

            DetallePedido detalle = new DetallePedido();

            detalle.setPedidoId(pedidoGuardado.getId());
            detalle.setProductoFirebaseId(
                    String.valueOf(producto.getId()));
            detalle.setNombreProducto(producto.getNombre());
            detalle.setPrecioUnitario(producto.getPrecio());
            detalle.setCantidad(item.getCantidad());

            detallePedidoRepository.save(detalle);
        }

        var detalles = detallePedidoRepository.findByPedidoId(
        	    pedidoGuardado.getId()
        	);

        	return new PedidoConfirmacionResponse(
        	    pedidoGuardado,
        	    detalles
        	);
        
    }
 // Listar todos los pedidos del más reciente al más antiguo.
    public List<Pedido> listarPedidos() {
        return pedidoRepository.findAllByOrderByCreadoEnDesc();
    }
 // Listar pedidos de un cliente específico.
    public List<PedidoConfirmacionResponse> listarPedidosCliente(Long usuarioId) {

        List<Pedido> pedidos =
                pedidoRepository.findByUsuarioIdOrderByCreadoEnDesc(usuarioId);

        List<PedidoConfirmacionResponse> respuesta = new ArrayList<>();

        for (Pedido pedido : pedidos) {

            var detalles = detallePedidoRepository.findByPedidoId(
                    pedido.getId()
            );

            respuesta.add(
                    new PedidoConfirmacionResponse(
                            pedido,
                            detalles
                    )
            );
        }

        return respuesta;
    }
 // Listar pedidos de un cliente mediante su correo.
    public List<PedidoConfirmacionResponse> listarPedidosClientePorEmail(String emailCliente) {

        if (emailCliente == null || emailCliente.isBlank()) {
            throw new IllegalArgumentException(
                    "No se pudo identificar al cliente."
            );
        }

        Usuario usuario = usuarioRepository.findByEmail(emailCliente)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró la cuenta del cliente."
                ));

        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new IllegalArgumentException(
                    "La cuenta del cliente está desactivada."
            );
        }

        return listarPedidosCliente(usuario.getId());
    }
 // Listar pedidos con sus productos y pagos para administración.
    public List<PedidoAdminResponse> listarPedidosAdmin() {

        List<Pedido> pedidos = listarPedidos();

        List<PedidoAdminResponse> respuesta = new ArrayList<>();

        for (Pedido pedido : pedidos) {

            var detalles = detallePedidoRepository.findByPedidoId(
                    pedido.getId()
            );

            var pago = pagoRepository.findByPedidoId(
                    pedido.getId()
            ).orElse(null);

            respuesta.add(
                    new PedidoAdminResponse(
                            pedido,
                            detalles,
                            pago
                    )
            );
        }

        return respuesta;
    }


@Transactional
public Pedido actualizarEstado(Long pedidoId, String nuevoEstado) {

    if (nuevoEstado == null || nuevoEstado.isBlank()) {
        throw new IllegalArgumentException(
                "El estado del pedido es obligatorio."
        );
    }

    String estado = nuevoEstado.trim().toUpperCase();

    List<String> estadosPermitidos = List.of(
            "PENDIENTE",
            "CONFIRMADO",
            "EN_PREPARACION",
            "EN_CAMINO",
            "ENTREGADO",
            "CANCELADO"
    );

    if (!estadosPermitidos.contains(estado)) {
        throw new IllegalArgumentException(
                "El estado indicado no es válido."
        );
    }

    Pedido pedido = pedidoRepository.findById(pedidoId)
            .orElseThrow(() -> new IllegalArgumentException(
                    "No se encontró el pedido."
            ));

    // Verificar que el pedido tenga un pago registrado y verificado.
    var pago = pagoRepository.findByPedidoId(pedidoId)
            .orElse(null);

    if (pago == null || !"VERIFICADO".equalsIgnoreCase(pago.getEstado())) {
        throw new IllegalArgumentException(
                "No puedes modificar el pedido porque su pago todavía no está verificado."
        );
    }

    pedido.setEstado(estado);

    return pedidoRepository.save(pedido);
}

    private void validarTexto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(
                    campo + " es obligatorio.");
        }
    }
}

