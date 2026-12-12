package com.marketflow.pedidos.infrastructure.pagos;

public class ClientePagosExterno {

    private boolean disponible = true;
    private int llamadasRecibidas;

    public String charge(long amountInCents, String currency, String reference) {
        llamadasRecibidas++;
        if (!disponible) {
            throw new IllegalStateException("Timeout: la pasarela externa no responde");
        }
        return amountInCents > 0 ? "APPROVED" : "DECLINED";
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }

    public int getLlamadasRecibidas() {
        return llamadasRecibidas;
    }
}
