package com.marketflow.pedidos.domain.model;

import com.marketflow.pedidos.domain.envio.TarifaEnvioStrategy;
import com.marketflow.pedidos.domain.exception.DominioException;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Pedido {

    private final String id;
    private final String clienteId;
    private final DireccionEntrega direccion;
    private final List<LineaPedido> lineas;
    private final Dinero costoEnvio;
    private EstadoPedido estado;

    private Pedido(Builder builder) {
        if (builder.clienteId == null || builder.clienteId.isBlank()) {
            throw new DominioException("El pedido debe pertenecer a un cliente");
        }
        if (builder.direccion == null) {
            throw new DominioException("El pedido debe tener una dirección de entrega");
        }
        if (builder.lineas.isEmpty()) {
            throw new DominioException("El pedido debe tener al menos un producto");
        }
        if (builder.tarifaEnvio == null) {
            throw new DominioException("El pedido debe indicar el tipo de envío");
        }
        this.id = UUID.randomUUID().toString().substring(0, 8);
        this.clienteId = builder.clienteId;
        this.direccion = builder.direccion;
        this.lineas = List.copyOf(builder.lineas);
        this.costoEnvio = builder.tarifaEnvio.calcular(subtotal());
        this.estado = EstadoPedido.PENDIENTE;
    }

    public static Builder builder() {
        return new Builder();
    }

    public Dinero subtotal() {
        return lineas.stream()
                .map(LineaPedido::subtotal)
                .reduce(Dinero.cero(), Dinero::sumar);
    }

    public Dinero total() {
        return subtotal().sumar(costoEnvio);
    }

    public void verificarPendienteDePago() {
        if (estado != EstadoPedido.PENDIENTE) {
            throw new DominioException("Solo se puede pagar un pedido pendiente. Estado actual: " + estado);
        }
    }

    public void confirmar() {
        verificarPendienteDePago();
        estado = EstadoPedido.CONFIRMADO;
    }

    public void cancelar() {
        if (estado == EstadoPedido.ENVIADO || estado == EstadoPedido.CANCELADO) {
            throw new DominioException("No se puede cancelar un pedido en estado " + estado);
        }
        estado = EstadoPedido.CANCELADO;
    }

    public void marcarEnviado() {
        if (estado != EstadoPedido.CONFIRMADO) {
            throw new DominioException("Solo se puede enviar un pedido confirmado. Estado actual: " + estado);
        }
        estado = EstadoPedido.ENVIADO;
    }

    public String getId() {
        return id;
    }

    public String getClienteId() {
        return clienteId;
    }

    public DireccionEntrega getDireccion() {
        return direccion;
    }

    public List<LineaPedido> getLineas() {
        return lineas;
    }

    public Dinero getCostoEnvio() {
        return costoEnvio;
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    public static class Builder {

        private String clienteId;
        private DireccionEntrega direccion;
        private TarifaEnvioStrategy tarifaEnvio;
        private final List<LineaPedido> lineas = new ArrayList<>();

        private Builder() {
        }

        public Builder cliente(String clienteId) {
            this.clienteId = clienteId;
            return this;
        }

        public Builder direccion(DireccionEntrega direccion) {
            this.direccion = direccion;
            return this;
        }

        public Builder envio(TarifaEnvioStrategy tarifaEnvio) {
            this.tarifaEnvio = tarifaEnvio;
            return this;
        }

        public Builder agregarLinea(LineaPedido linea) {
            this.lineas.add(linea);
            return this;
        }

        public Pedido build() {
            return new Pedido(this);
        }
    }
}
