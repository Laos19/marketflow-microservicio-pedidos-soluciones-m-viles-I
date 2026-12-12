package com.marketflow.pedidos.infrastructure.pagos;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.function.Supplier;

public class CircuitBreaker {

    private final int umbralFallos;
    private final Duration tiempoEspera;
    private final Clock reloj;

    private EstadoCircuito estado = EstadoCircuito.CERRADO;
    private int fallosConsecutivos;
    private Instant instanteApertura;

    public CircuitBreaker(int umbralFallos, Duration tiempoEspera, Clock reloj) {
        this.umbralFallos = umbralFallos;
        this.tiempoEspera = tiempoEspera;
        this.reloj = reloj;
    }

    public <T> T ejecutar(Supplier<T> accion, Supplier<T> fallback) {
        if (estado == EstadoCircuito.ABIERTO) {
            if (!terminoTiempoEspera()) {
                return fallback.get();
            }
            estado = EstadoCircuito.SEMI_ABIERTO;
        }

        try {
            T resultado = accion.get();
            registrarExito();
            return resultado;
        } catch (RuntimeException e) {
            registrarFallo();
            return fallback.get();
        }
    }

    public EstadoCircuito getEstado() {
        return estado;
    }

    private boolean terminoTiempoEspera() {
        return !reloj.instant().isBefore(instanteApertura.plus(tiempoEspera));
    }

    private void registrarExito() {
        fallosConsecutivos = 0;
        estado = EstadoCircuito.CERRADO;
    }

    private void registrarFallo() {
        fallosConsecutivos++;
        if (estado == EstadoCircuito.SEMI_ABIERTO || fallosConsecutivos >= umbralFallos) {
            abrir();
        }
    }

    private void abrir() {
        estado = EstadoCircuito.ABIERTO;
        instanteApertura = reloj.instant();
    }
}
