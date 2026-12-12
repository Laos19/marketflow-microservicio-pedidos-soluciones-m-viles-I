package com.marketflow.pedidos.presentation;

import com.marketflow.pedidos.application.port.ResultadoPago;
import com.marketflow.pedidos.application.usecase.CrearPedidoCommand;
import com.marketflow.pedidos.application.usecase.CrearPedidoUseCase;
import com.marketflow.pedidos.application.usecase.PagarPedidoUseCase;
import com.marketflow.pedidos.domain.exception.DominioException;
import com.marketflow.pedidos.domain.model.Pedido;

public class PedidoController {

    private final CrearPedidoUseCase crearPedido;
    private final PagarPedidoUseCase pagarPedido;

    public PedidoController(CrearPedidoUseCase crearPedido, PagarPedidoUseCase pagarPedido) {
        this.crearPedido = crearPedido;
        this.pagarPedido = pagarPedido;
    }

    public Respuesta crear(CrearPedidoCommand comando) {
        try {
            Pedido pedido = crearPedido.ejecutar(comando);
            return new Respuesta(201, "Pedido " + pedido.getId() + " creado. Subtotal: " + pedido.subtotal()
                    + ", envío: " + pedido.getCostoEnvio() + ", total: " + pedido.total());
        } catch (DominioException e) {
            return new Respuesta(400, e.getMessage());
        }
    }

    public Respuesta pagar(String pedidoId) {
        try {
            ResultadoPago resultado = pagarPedido.ejecutar(pedidoId);
            return switch (resultado) {
                case APROBADO -> new Respuesta(200, "Pago aprobado, pedido confirmado");
                case RECHAZADO -> new Respuesta(402, "Pago rechazado, pedido cancelado");
                case NO_DISPONIBLE -> new Respuesta(503,
                        "Servicio de pagos no disponible, el pedido queda pendiente para reintentar");
            };
        } catch (DominioException e) {
            return new Respuesta(400, e.getMessage());
        }
    }
}
