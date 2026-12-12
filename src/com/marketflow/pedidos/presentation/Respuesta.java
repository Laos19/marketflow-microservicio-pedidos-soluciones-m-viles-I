package com.marketflow.pedidos.presentation;

public record Respuesta(int codigo, String mensaje) {

    @Override
    public String toString() {
        return codigo + " - " + mensaje;
    }
}
