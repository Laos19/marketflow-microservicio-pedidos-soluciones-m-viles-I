package com.marketflow.pedidos.application.usecase;

import com.marketflow.pedidos.domain.model.TipoEnvio;

import java.util.List;

public record CrearPedidoCommand(
        String clienteId,
        String direccion,
        String distrito,
        String ciudad,
        List<ItemPedidoCommand> items,
        TipoEnvio tipoEnvio) {
}
