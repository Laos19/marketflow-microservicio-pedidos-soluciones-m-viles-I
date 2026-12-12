package com.marketflow.pedidos.domain.model;

import com.marketflow.pedidos.domain.exception.DominioException;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record Dinero(BigDecimal monto, String moneda) {

    private static final String SOLES = "PEN";

    public Dinero {
        if (monto == null || monto.signum() < 0) {
            throw new DominioException("El monto no puede ser negativo");
        }
        if (moneda == null || moneda.isBlank()) {
            throw new DominioException("La moneda es obligatoria");
        }
        monto = monto.setScale(2, RoundingMode.HALF_UP);
    }

    public static Dinero soles(String monto) {
        return new Dinero(new BigDecimal(monto), SOLES);
    }

    public static Dinero cero() {
        return soles("0");
    }

    public Dinero sumar(Dinero otro) {
        validarMismaMoneda(otro);
        return new Dinero(monto.add(otro.monto), moneda);
    }

    public Dinero multiplicar(int cantidad) {
        return new Dinero(monto.multiply(BigDecimal.valueOf(cantidad)), moneda);
    }

    public boolean esMayorOIgualQue(Dinero otro) {
        validarMismaMoneda(otro);
        return monto.compareTo(otro.monto) >= 0;
    }

    private void validarMismaMoneda(Dinero otro) {
        if (!moneda.equals(otro.moneda)) {
            throw new DominioException("No se pueden operar montos de monedas distintas");
        }
    }

    @Override
    public String toString() {
        return moneda + " " + monto;
    }
}
