# MarketFlow - Microservicio de Pedidos (prototipo)

Prototipo funcional del núcleo del Microservicio de Pedidos de MarketFlow (Actividad 4 de la Práctica Grupal - Unidad 3, Patrones de Software).

## Requisitos

- JDK 17 o superior (`java -version` y `javac -version`).
- No necesita Maven, Gradle ni librerías externas.

## Cómo ejecutar

Desde la carpeta raíz del repositorio (donde está este README):

**Linux / macOS / Git Bash**

```bash
javac -d out $(find src -name "*.java")
java -cp out com.marketflow.pedidos.Main
```

**Windows (PowerShell)**

```powershell
javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out com.marketflow.pedidos.Main
```

Si las tildes se ven mal en la consola de Windows, ejecute `chcp 65001` antes de `java`.

## Qué demuestra la clase Main

| Escenario | Qué ocurre |
|---|---|
| 1. Flujo exitoso | Se crea un pedido con envío estándar, se paga y queda `CONFIRMADO`. Se publican `PedidoCreado` y `PedidoConfirmado`. |
| 2. Invariantes de dominio | Se rechazan un pedido sin productos, una línea con cantidad 0 y el pago de un pedido ya confirmado (respuesta 400). |
| 3. Circuit Breaker | La pasarela deja de responder: tras 3 fallos el circuito pasa a `ABIERTO` y deja de llamarla (fallback 503, el pedido queda `PENDIENTE`). Después de 2 s pasa a `SEMI_ABIERTO`, la llamada de prueba funciona y vuelve a `CERRADO`. |

## Estructura (Clean Architecture)

```
src/com/marketflow/pedidos/
├── Main.java                         composición de dependencias y demostración
├── domain/                           reglas de negocio, sin dependencias externas
│   ├── model/                        Pedido (agregado raíz), LineaPedido, Dinero, DireccionEntrega, EstadoPedido, TipoEnvio
│   ├── envio/                        TarifaEnvioStrategy, EnvioEstandar, EnvioExpress
│   ├── repository/                   PedidoRepository (contrato)
│   └── exception/                    DominioException
├── application/
│   ├── port/                         PasarelaPagoPort, PublicadorEventosPort, ResultadoPago
│   └── usecase/                      CrearPedidoUseCase, PagarPedidoUseCase, comandos
├── infrastructure/
│   ├── persistence/                  InMemoryPedidoRepository
│   ├── pagos/                        PasarelaPagoAdapter, ClientePagosExterno, CircuitBreaker, PasarelaPagoConCircuitBreaker
│   └── eventos/                      ConsolaPublicadorEventos
└── presentation/                     PedidoController, Respuesta
```

Las dependencias apuntan hacia el dominio: `infrastructure` implementa las interfaces de `domain` y `application`, y solo `Main` conoce las clases concretas.

## Patrones aplicados

| Patrón | Tipo | Clases |
|---|---|---|
| Builder | Creacional (GoF) | `Pedido.Builder` |
| Adapter | Estructural (GoF) | `PasarelaPagoAdapter` adapta `ClientePagosExterno` a `PasarelaPagoPort` |
| Decorator | Estructural (GoF) | `PasarelaPagoConCircuitBreaker` envuelve la pasarela sin modificarla |
| Strategy | Comportamiento (GoF) | `TarifaEnvioStrategy`, `EnvioEstandar`, `EnvioExpress` |
| Repository | Persistencia | `PedidoRepository` / `InMemoryPedidoRepository` |
| Circuit Breaker | Resiliencia | `CircuitBreaker` con estados `CERRADO`, `ABIERTO` y `SEMI_ABIERTO` |

## Diagramas

Los fuentes PlantUML de las actividades 2 y 3 están en `docs/`.
