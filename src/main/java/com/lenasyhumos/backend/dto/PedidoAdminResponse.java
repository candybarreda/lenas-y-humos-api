
package com.lenasyhumos.backend.dto;

import java.util.List;

import com.lenasyhumos.backend.entity.Pedido;
import com.lenasyhumos.backend.entity.DetallePedido;
import com.lenasyhumos.backend.entity.Pago;

public class PedidoAdminResponse {

    private Pedido pedido;
    private List<DetallePedido> detalles;
    private Pago pago;
  
    
    public PedidoAdminResponse(
            Pedido pedido,
            List<DetallePedido> detalles,
            Pago pago) {

        this.pedido = pedido;
        this.detalles = detalles;
        this.pago = pago;
    }

    public Pedido getPedido() {
        return pedido;
    }

    public List<DetallePedido> getDetalles() {
        return detalles;
    }

    public Pago getPago() {
        return pago;
    }
}

