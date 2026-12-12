package com.marketflow.pedidos.domain.repository;

import com.marketflow.pedidos.domain.model.Pedido;

import java.util.Optional;

public interface PedidoRepository {

    void guardar(Pedido pedido);

    Optional<Pedido> buscarPorId(String id);
}
