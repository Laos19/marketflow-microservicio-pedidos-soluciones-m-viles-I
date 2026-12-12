package com.marketflow.pedidos.application.usecase;

public record ItemPedidoCommand(String productoId, String nombreProducto, String precioUnitario, int cantidad) {
}
