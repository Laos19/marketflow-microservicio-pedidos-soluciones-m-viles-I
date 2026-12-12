package com.marketflow.pedidos.domain.envio;

import com.marketflow.pedidos.domain.model.Dinero;
import com.marketflow.pedidos.domain.model.TipoEnvio;

public class EnvioEstandar implements TarifaEnvioStrategy {

    private static final Dinero TARIFA = Dinero.soles("10.00");
    private static final Dinero MINIMO_ENVIO_GRATIS = Dinero.soles("200.00");

    @Override
    public TipoEnvio tipo() {
        return TipoEnvio.ESTANDAR;
    }

    @Override
    public Dinero calcular(Dinero subtotal) {
        return subtotal.esMayorOIgualQue(MINIMO_ENVIO_GRATIS) ? Dinero.cero() : TARIFA;
    }
}
