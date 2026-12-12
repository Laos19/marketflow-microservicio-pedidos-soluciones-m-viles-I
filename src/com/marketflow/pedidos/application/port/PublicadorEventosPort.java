package com.marketflow.pedidos.application.port;

public interface PublicadorEventosPort {

    void publicar(String evento, String pedidoId);
}
