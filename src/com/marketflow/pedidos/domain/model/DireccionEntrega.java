package com.marketflow.pedidos.domain.model;

import com.marketflow.pedidos.domain.exception.DominioException;

public record DireccionEntrega(String direccion, String distrito, String ciudad) {

    public DireccionEntrega {
        validarCampo(direccion, "dirección");
        validarCampo(distrito, "distrito");
        validarCampo(ciudad, "ciudad");
    }

    private static void validarCampo(String valor, String nombre) {
        if (valor == null || valor.isBlank()) {
            throw new DominioException("Falta el campo " + nombre + " en la dirección de entrega");
        }
    }

    @Override
    public String toString() {
        return direccion + ", " + distrito + ", " + ciudad;
    }
}
