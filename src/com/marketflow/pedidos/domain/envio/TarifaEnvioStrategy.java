package com.marketflow.pedidos.domain.envio;

import com.marketflow.pedidos.domain.model.Dinero;
import com.marketflow.pedidos.domain.model.TipoEnvio;

public interface TarifaEnvioStrategy {

    TipoEnvio tipo();

    Dinero calcular(Dinero subtotal);
}
