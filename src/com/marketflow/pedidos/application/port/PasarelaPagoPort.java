package com.marketflow.pedidos.application.port;

import com.marketflow.pedidos.domain.model.Dinero;

public interface PasarelaPagoPort {

    ResultadoPago cobrar(String pedidoId, Dinero monto);
}
