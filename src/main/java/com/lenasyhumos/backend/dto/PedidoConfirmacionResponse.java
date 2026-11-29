
package com.lenasyhumos.backend.dto;

import java.util.List;
import com.lenasyhumos.backend.entity.Pedido;
import com.lenasyhumos.backend.entity.DetallePedido;

public class PedidoConfirmacionResponse {

    private Pedido pedido;
    private List<DetallePedido> detalles;

    public PedidoConfirmacionResponse(
            Pedido pedido,
            List<DetallePedido> detalles) {
        this.pedido = pedido;
        this.detalles = detalles;
    }

    public Pedido getPedido() {
        return pedido;
    }

    public List<DetallePedido> getDetalles() {
        return detalles;
    }
}
