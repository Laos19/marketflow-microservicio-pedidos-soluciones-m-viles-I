package com.marketflow.pedidos.infrastructure.eventos;

import com.marketflow.pedidos.application.port.PublicadorEventosPort;

public class ConsolaPublicadorEventos implements PublicadorEventosPort {

    @Override
    public void publicar(String evento, String pedidoId) {
        System.out.println("   [broker] evento publicado: " + evento + " (pedido " + pedidoId + ")");
    }
}
