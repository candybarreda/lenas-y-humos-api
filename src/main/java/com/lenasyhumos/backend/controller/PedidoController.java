
package com.lenasyhumos.backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.lenasyhumos.backend.dto.PedidoConfirmacionResponse;
import com.lenasyhumos.backend.dto.CrearPedidoRequest;
import com.lenasyhumos.backend.entity.Pedido;
import com.lenasyhumos.backend.service.PedidoService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
@RestController
@RequestMapping("/api/pedidos")
@CrossOrigin(origins = "*")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @PostMapping
    public ResponseEntity<?> crearPedido(
            @RequestBody CrearPedidoRequest request,
            Authentication authentication) {

        try {
            String emailCliente = null;

            // Identificar si quien realiza la compra es un cliente.
            if (authentication != null
                    && authentication.getAuthorities().stream()
                            .map(GrantedAuthority::getAuthority)
                            .anyMatch("ROLE_CLIENTE"::equals)) {

                emailCliente = authentication.getName();
            }

            PedidoConfirmacionResponse pedido =
                    pedidoService.crearPedido(request, emailCliente);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(pedido);

        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .badRequest()
                    .body(java.util.Map.of("error", e.getMessage()));
        }
    }
 // Listar todos los pedidos (administrador).
    @GetMapping
    public ResponseEntity<?> listarPedidos(Authentication authentication) {

        if (authentication == null ||
                authentication.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .noneMatch("ROLE_ADMIN"::equals)) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(java.util.Map.of(
                            "error", "No tienes permisos para consultar los pedidos."
                    ));
        }

        return ResponseEntity.ok(pedidoService.listarPedidosAdmin());
    
    }
 // Consultar los pedidos del cliente autenticado.
    @GetMapping("/mis-pedidos")
    public ResponseEntity<?> listarMisPedidos(Authentication authentication) {

        if (authentication == null ||
                authentication.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .noneMatch("ROLE_CLIENTE"::equals)) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(java.util.Map.of(
                            "error",
                            "No tienes permisos para consultar estos pedidos."
                    ));
        }

        try {
            return ResponseEntity.ok(
                    pedidoService.listarPedidosClientePorEmail(
                            authentication.getName()
                    )
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(java.util.Map.of("error", e.getMessage()));
        }
    }
    // Actualizar el estado de un pedido (solo administrador).
    @PutMapping("/{id}/estado")
    public ResponseEntity<?> actualizarEstado(
            @PathVariable Long id,
            @RequestBody java.util.Map<String, String> request,
            Authentication authentication) {

        if (authentication == null ||
                authentication.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .noneMatch("ROLE_ADMIN"::equals)) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(java.util.Map.of(
                            "error", "No tienes permisos para actualizar pedidos."
                    ));
        }

        try {
            Pedido pedido = pedidoService.actualizarEstado(
                    id,
                    request.get("estado")
            );

            return ResponseEntity.ok(pedido);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(java.util.Map.of("error", e.getMessage()));
        }
    }

}

