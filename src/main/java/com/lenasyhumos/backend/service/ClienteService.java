
package com.lenasyhumos.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lenasyhumos.backend.dto.ClientePerfilResponse;
import com.lenasyhumos.backend.dto.DetallePedidoHistorialResponse;
import com.lenasyhumos.backend.dto.PedidoHistorialResponse;
import com.lenasyhumos.backend.entity.Pedido;
import com.lenasyhumos.backend.repository.DetallePedidoRepository;
import com.lenasyhumos.backend.repository.PedidoRepository;
import com.lenasyhumos.backend.repository.UsuarioRepository;
import com.lenasyhumos.backend.usuario.Usuario;

@Service
public class ClienteService {

    private final UsuarioRepository usuarioRepository;
    private final PedidoRepository pedidoRepository;
    private final DetallePedidoRepository detallePedidoRepository;

    public ClienteService(
            UsuarioRepository usuarioRepository,
            PedidoRepository pedidoRepository,
            DetallePedidoRepository detallePedidoRepository) {

        this.usuarioRepository = usuarioRepository;
        this.pedidoRepository = pedidoRepository;
        this.detallePedidoRepository = detallePedidoRepository;
    }

    @Transactional(readOnly = true)
    public ClientePerfilResponse obtenerPerfil(String email) {

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró la cuenta del cliente."));

        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new IllegalArgumentException(
                    "La cuenta del cliente está desactivada.");
        }

        return new ClientePerfilResponse(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getTelefono(),
                usuario.getEmail(),
                usuario.getCreadoEn()
        );
    }

    @Transactional(readOnly = true)
    public List<PedidoHistorialResponse> obtenerMisPedidos(String email) {

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró la cuenta del cliente."));

        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new IllegalArgumentException(
                    "La cuenta del cliente está desactivada.");
        }

        List<Pedido> pedidos =
                pedidoRepository.findByUsuarioIdOrderByCreadoEnDesc(
                        usuario.getId()
                );

        return pedidos.stream().map(pedido -> {

            List<DetallePedidoHistorialResponse> productos =
                    detallePedidoRepository.findByPedidoId(pedido.getId())
                            .stream()
                            .map(detalle ->
                                    new DetallePedidoHistorialResponse(
                                            detalle.getNombreProducto(),
                                            detalle.getPrecioUnitario(),
                                            detalle.getCantidad()
                                    )
                            )
                            .toList();

            return new PedidoHistorialResponse(
                    pedido.getNumeroPedido(),
                    pedido.getCreadoEn(),
                    pedido.getTipoEntrega(),
                    pedido.getNombreZona(),
                    pedido.getDireccion(),
                    pedido.getSubtotal(),
                    pedido.getTarifaDelivery(),
                    pedido.getDescuento(),
                    pedido.getTotal(),
                    pedido.getEstado(),
                    productos
            );

        }).toList();
    }
}
