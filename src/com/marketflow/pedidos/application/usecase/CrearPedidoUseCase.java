package com.marketflow.pedidos.application.usecase;

import com.marketflow.pedidos.application.port.PublicadorEventosPort;
import com.marketflow.pedidos.domain.envio.TarifaEnvioStrategy;
import com.marketflow.pedidos.domain.exception.DominioException;
import com.marketflow.pedidos.domain.model.Dinero;
import com.marketflow.pedidos.domain.model.DireccionEntrega;
import com.marketflow.pedidos.domain.model.LineaPedido;
import com.marketflow.pedidos.domain.model.Pedido;
import com.marketflow.pedidos.domain.model.TipoEnvio;
import com.marketflow.pedidos.domain.repository.PedidoRepository;

import java.util.List;

public class CrearPedidoUseCase {

    private final PedidoRepository repositorio;
    private final PublicadorEventosPort publicador;
    private final List<TarifaEnvioStrategy> tarifasEnvio;

    public CrearPedidoUseCase(PedidoRepository repositorio,
                              PublicadorEventosPort publicador,
                              List<TarifaEnvioStrategy> tarifasEnvio) {
        this.repositorio = repositorio;
        this.publicador = publicador;
        this.tarifasEnvio = List.copyOf(tarifasEnvio);
    }

    public Pedido ejecutar(CrearPedidoCommand comando) {
        Pedido.Builder builder = Pedido.builder()
                .cliente(comando.clienteId())
                .direccion(new DireccionEntrega(comando.direccion(), comando.distrito(), comando.ciudad()))
                .envio(buscarTarifa(comando.tipoEnvio()));
        comando.items().forEach(item -> builder.agregarLinea(aLinea(item)));

        Pedido pedido = builder.build();
        repositorio.guardar(pedido);
        publicador.publicar("PedidoCreado", pedido.getId());
        return pedido;
    }

    private LineaPedido aLinea(ItemPedidoCommand item) {
        return new LineaPedido(item.productoId(), item.nombreProducto(),
                Dinero.soles(item.precioUnitario()), item.cantidad());
    }

    private TarifaEnvioStrategy buscarTarifa(TipoEnvio tipo) {
        return tarifasEnvio.stream()
                .filter(tarifa -> tarifa.tipo() == tipo)
                .findFirst()
                .orElseThrow(() -> new DominioException("Tipo de envío no soportado: " + tipo));
    }
}
