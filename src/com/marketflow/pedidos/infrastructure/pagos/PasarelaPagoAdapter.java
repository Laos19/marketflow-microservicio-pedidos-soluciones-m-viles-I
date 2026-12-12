package com.marketflow.pedidos.infrastructure.pagos;

import com.marketflow.pedidos.application.port.PasarelaPagoPort;
import com.marketflow.pedidos.application.port.ResultadoPago;
import com.marketflow.pedidos.domain.model.Dinero;

public class PasarelaPagoAdapter implements PasarelaPagoPort {

    private final ClientePagosExterno cliente;

    public PasarelaPagoAdapter(ClientePagosExterno cliente) {
        this.cliente = cliente;
    }

    @Override
    public ResultadoPago cobrar(String pedidoId, Dinero monto) {
        long montoEnCentimos = monto.monto().movePointRight(2).longValueExact();
        String respuesta = cliente.charge(montoEnCentimos, monto.moneda(), pedidoId);
        return "APPROVED".equals(respuesta) ? ResultadoPago.APROBADO : ResultadoPago.RECHAZADO;
    }
}
