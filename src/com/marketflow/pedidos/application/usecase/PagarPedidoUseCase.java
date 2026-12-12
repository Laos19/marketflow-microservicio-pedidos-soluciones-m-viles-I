package com.marketflow.pedidos.application.usecase;

import com.marketflow.pedidos.application.port.PasarelaPagoPort;
import com.marketflow.pedidos.application.port.PublicadorEventosPort;
import com.marketflow.pedidos.application.port.ResultadoPago;
import com.marketflow.pedidos.domain.exception.DominioException;
import com.marketflow.pedidos.domain.model.Pedido;
import com.marketflow.pedidos.domain.repository.PedidoRepository;

public class PagarPedidoUseCase {

    private final PedidoRepository repositorio;
    private final PasarelaPagoPort pasarelaPago;
    private final PublicadorEventosPort publicador;

    public PagarPedidoUseCase(PedidoRepository repositorio,
                              PasarelaPagoPort pasarelaPago,
                              PublicadorEventosPort publicador) {
        this.repositorio = repositorio;
        this.pasarelaPago = pasarelaPago;
        this.publicador = publicador;
    }

    public ResultadoPago ejecutar(String pedidoId) {
        Pedido pedido = repositorio.buscarPorId(pedidoId)
                .orElseThrow(() -> new DominioException("No existe el pedido " + pedidoId));
        pedido.verificarPendienteDePago();

        ResultadoPago resultado = pasarelaPago.cobrar(pedido.getId(), pedido.total());

        switch (resultado) {
            case APROBADO -> {
                pedido.confirmar();
                publicador.publicar("PedidoConfirmado", pedido.getId());
            }
            case RECHAZADO -> {
                pedido.cancelar();
                publicador.publicar("PedidoCancelado", pedido.getId());
            }
            case NO_DISPONIBLE -> {
            }
        }

        repositorio.guardar(pedido);
        return resultado;
    }
}
