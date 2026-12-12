package com.marketflow.pedidos.domain.envio;

import com.marketflow.pedidos.domain.model.Dinero;
import com.marketflow.pedidos.domain.model.TipoEnvio;

public class EnvioExpress implements TarifaEnvioStrategy {

    private static final Dinero TARIFA = Dinero.soles("25.00");

    @Override
    public TipoEnvio tipo() {
        return TipoEnvio.EXPRESS;
    }

    @Override
    public Dinero calcular(Dinero subtotal) {
        return TARIFA;
    }
}
