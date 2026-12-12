package com.marketflow.pedidos;

import com.marketflow.pedidos.application.usecase.CrearPedidoCommand;
import com.marketflow.pedidos.application.usecase.CrearPedidoUseCase;
import com.marketflow.pedidos.application.usecase.ItemPedidoCommand;
import com.marketflow.pedidos.application.usecase.PagarPedidoUseCase;
import com.marketflow.pedidos.domain.envio.EnvioEstandar;
import com.marketflow.pedidos.domain.envio.EnvioExpress;
import com.marketflow.pedidos.domain.model.TipoEnvio;
import com.marketflow.pedidos.infrastructure.eventos.ConsolaPublicadorEventos;
import com.marketflow.pedidos.infrastructure.pagos.CircuitBreaker;
import com.marketflow.pedidos.infrastructure.pagos.ClientePagosExterno;
import com.marketflow.pedidos.infrastructure.pagos.PasarelaPagoAdapter;
import com.marketflow.pedidos.infrastructure.pagos.PasarelaPagoConCircuitBreaker;
import com.marketflow.pedidos.infrastructure.persistence.InMemoryPedidoRepository;
import com.marketflow.pedidos.presentation.PedidoController;
import com.marketflow.pedidos.presentation.Respuesta;

import java.time.Clock;
import java.time.Duration;
import java.util.List;

public class Main {

    private static final Duration TIEMPO_ESPERA = Duration.ofSeconds(2);

    public static void main(String[] args) throws InterruptedException {
        InMemoryPedidoRepository repositorio = new InMemoryPedidoRepository();
        ConsolaPublicadorEventos publicador = new ConsolaPublicadorEventos();
        ClientePagosExterno clientePagos = new ClientePagosExterno();
        CircuitBreaker circuitBreaker = new CircuitBreaker(3, TIEMPO_ESPERA, Clock.systemUTC());

        PedidoController controller = new PedidoController(
                new CrearPedidoUseCase(repositorio, publicador, List.of(new EnvioEstandar(), new EnvioExpress())),
                new PagarPedidoUseCase(repositorio,
                        new PasarelaPagoConCircuitBreaker(new PasarelaPagoAdapter(clientePagos), circuitBreaker),
                        publicador));

        titulo("ESCENARIO 1: Flujo exitoso");
        CrearPedidoCommand pedidoValido = new CrearPedidoCommand("CLI-001", "Av. Bolognesi 1250", "Tacna", "Tacna", List.of(
                new ItemPedidoCommand("P-100", "Audífonos inalámbricos", "89.90", 1),
                new ItemPedidoCommand("P-200", "Cargador USB-C", "35.50", 2)),
                TipoEnvio.ESTANDAR);
        Respuesta creado = controller.crear(pedidoValido);
        mostrar("POST /pedidos", creado);
        String pedidoId = extraerId(creado);
        mostrar("POST /pedidos/" + pedidoId + "/pagar", controller.pagar(pedidoId));
        mostrarEstado(repositorio, pedidoId);

        titulo("ESCENARIO 2: Rechazo por invariante de dominio");
        mostrar("POST /pedidos (sin productos)", controller.crear(
                new CrearPedidoCommand("CLI-002", "Av. Bolognesi 1250", "Tacna", "Tacna", List.of(), TipoEnvio.EXPRESS)));
        mostrar("POST /pedidos (cantidad 0)", controller.crear(
                new CrearPedidoCommand("CLI-002", "Av. Bolognesi 1250", "Tacna", "Tacna",
                        List.of(new ItemPedidoCommand("P-300", "Mouse gamer", "120.00", 0)),
                        TipoEnvio.EXPRESS)));
        mostrar("POST /pedidos/" + pedidoId + "/pagar (ya confirmado)", controller.pagar(pedidoId));

        titulo("ESCENARIO 3: Circuit Breaker ante fallos consecutivos");
        String otroPedidoId = extraerId(controller.crear(new CrearPedidoCommand("CLI-003", "Calle Zela 420", "Tacna", "Tacna",
                List.of(new ItemPedidoCommand("P-400", "Teclado mecánico", "250.00", 1)),
                TipoEnvio.EXPRESS)));
        clientePagos.setDisponible(false);
        System.out.println("-> La pasarela externa deja de responder");
        int llamadasPrevias = clientePagos.getLlamadasRecibidas();
        for (int intento = 1; intento <= 4; intento++) {
            Respuesta respuesta = controller.pagar(otroPedidoId);
            System.out.println("Intento " + intento + ": " + respuesta.codigo()
                    + " | circuito: " + circuitBreaker.getEstado()
                    + " | llamadas reales a la pasarela: " + (clientePagos.getLlamadasRecibidas() - llamadasPrevias));
        }
        System.out.println("Respuesta de contingencia: " + controller.pagar(otroPedidoId).mensaje());
        mostrarEstado(repositorio, otroPedidoId);

        clientePagos.setDisponible(true);
        System.out.println("-> La pasarela se recupera. Esperando " + TIEMPO_ESPERA.toSeconds() + " s...");
        Thread.sleep(TIEMPO_ESPERA.toMillis());
        Respuesta reintento = controller.pagar(otroPedidoId);
        System.out.println("Intento de prueba (SEMI_ABIERTO): " + reintento
                + " | circuito: " + circuitBreaker.getEstado());
        mostrarEstado(repositorio, otroPedidoId);
    }

    private static void titulo(String texto) {
        System.out.println();
        System.out.println("=== " + texto + " ===");
    }

    private static void mostrar(String peticion, Respuesta respuesta) {
        System.out.println(peticion + " -> " + respuesta);
    }

    private static void mostrarEstado(InMemoryPedidoRepository repositorio, String pedidoId) {
        repositorio.buscarPorId(pedidoId).ifPresent(pedido ->
                System.out.println("Estado del pedido " + pedidoId + ": " + pedido.getEstado()));
    }

    private static String extraerId(Respuesta respuesta) {
        return respuesta.mensaje().split(" ")[1];
    }
}
