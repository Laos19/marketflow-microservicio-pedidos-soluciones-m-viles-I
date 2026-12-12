package com.marketflow.pedidos.domain.exception;

public class DominioException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public DominioException(String mensaje) {
        super(mensaje);
    }
}
