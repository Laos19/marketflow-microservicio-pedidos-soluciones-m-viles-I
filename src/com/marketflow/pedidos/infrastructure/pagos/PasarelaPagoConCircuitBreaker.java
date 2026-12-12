package com.marketflow.pedidos.infrastructure.pagos;

import com.marketflow.pedidos.application.port.PasarelaPagoPort;
import com.marketflow.pedidos.application.port.ResultadoPago;
import com.marketflow.pedidos.domain.model.Dinero;

public class PasarelaPagoConCircuitBreaker implements PasarelaPagoPort {

    private final PasarelaPagoPort pasarela;
    private final CircuitBreaker circuitBreaker;

    public PasarelaPagoConCircuitBreaker(PasarelaPagoPort pasarela, CircuitBreaker circuitBreaker) {
        this.pasarela = pasarela;
        this.circuitBreaker = circuitBreaker;
    }

    @Override
    public ResultadoPago cobrar(String pedidoId, Dinero monto) {
        return circuitBreaker.ejecutar(
                () -> pasarela.cobrar(pedidoId, monto),
                () -> ResultadoPago.NO_DISPONIBLE);
    }
}
