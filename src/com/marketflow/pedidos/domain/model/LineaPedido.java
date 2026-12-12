package com.marketflow.pedidos.domain.model;

import com.marketflow.pedidos.domain.exception.DominioException;

public record LineaPedido(String productoId, String nombreProducto, Dinero precioUnitario, int cantidad) {

    public LineaPedido {
        if (productoId == null || productoId.isBlank()) {
            throw new DominioException("La línea de pedido debe indicar el producto");
        }
        if (precioUnitario == null) {
            throw new DominioException("La línea de pedido debe indicar el precio unitario");
        }
        if (cantidad <= 0) {
            throw new DominioException("La cantidad de " + nombreProducto + " debe ser mayor a cero");
        }
    }

    public Dinero subtotal() {
        return precioUnitario.multiplicar(cantidad);
    }
}
