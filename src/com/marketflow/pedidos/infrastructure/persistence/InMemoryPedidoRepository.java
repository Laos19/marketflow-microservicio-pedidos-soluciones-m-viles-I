package com.marketflow.pedidos.infrastructure.persistence;

import com.marketflow.pedidos.domain.model.Pedido;
import com.marketflow.pedidos.domain.repository.PedidoRepository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryPedidoRepository implements PedidoRepository {

    private final Map<String, Pedido> pedidos = new ConcurrentHashMap<>();

    @Override
    public void guardar(Pedido pedido) {
        pedidos.put(pedido.getId(), pedido);
    }

    @Override
    public Optional<Pedido> buscarPorId(String id) {
        return Optional.ofNullable(pedidos.get(id));
    }
}
