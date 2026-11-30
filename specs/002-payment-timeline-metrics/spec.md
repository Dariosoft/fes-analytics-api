# Spec 002 — Timeline y métricas de pagos aprobados

## Contexto y objetivo

La analítica ya proyecta `order.placed` en el timeline y en las métricas de ventas. La Fase 3
agrega el resultado del pago: el timeline debe mostrar `order.paid` y `order.cancelled`, y las
métricas deben distinguir pedidos creados de pagos aprobados, sin doble conteo y de forma idempotente.

## Usuarios / actores

- Vendedor y equipo de negocio, que consultan timeline y métricas.
- `order-api`, productor de `order.paid` / `order.cancelled`.
- `infra`, que mantiene el topic `orders.events`.

## Historias de usuario

- H1: Como negocio quiero ver en el timeline cuándo se pagó o canceló un pedido.
- H2: Como negocio quiero métricas de pagos aprobados separadas de los pedidos creados.
- H3: Como operador quiero que reentregas y eventos fuera de orden no inflen las métricas.

## Requisitos funcionales (criterios de aceptación en EARS)

- RF-1: EL SISTEMA consumirá `orders.events` en el consumer group `analytics.timeline`.
- RF-2: EL SISTEMA consumirá `orders.events` en el consumer group `analytics.metrics`.
- RF-3: CUANDO reciba `order.paid`, EL SISTEMA lo proyectará en el timeline con su `eventId`, `orderId`, `tenantId`, `occurredAt`, `total`, `currency` y payload.
- RF-4: CUANDO reciba `order.cancelled`, EL SISTEMA lo proyectará en el timeline con los mismos campos.
- RF-5: CUANDO reciba por primera vez `order.paid`, EL SISTEMA incrementará en uno la cantidad de pagos aprobados y sumará el total al monto aprobado por tenant y moneda.
- RF-6: SI el evento ya fue procesado por `eventId` en el mismo consumer group, ENTONCES EL SISTEMA no lo reproyectará ni volverá a incrementar métricas.
- RF-7: MIENTRAS el evento sea `order.placed`, EL SISTEMA mantendrá las métricas de pedidos creados sin alterar las de pagos aprobados.
- RF-8: SI `order.paid` no trae `total` o `currency` utilizables, ENTONCES EL SISTEMA lo proyectará en el timeline y no incrementará las métricas de pagos.
- RF-9: SI la proyección no queda confirmada, ENTONCES EL SISTEMA no avanzará el offset de Kafka.
- RF-10: EL SISTEMA expondrá en `/analytics` las métricas con `orders_count`, `total_amount`, `paid_orders_count` y `paid_total_amount` por tenant y moneda.
- RF-11: EL SISTEMA conservará `/analytics`, las variables de entorno, los health checks y las métricas de Actuator.

## Requisitos no funcionales

- Idempotencia por `eventId` y consumer group.
- Proyecciones separadas de las consultas HTTP.
- Migración Flyway para las nuevas columnas.
- Sin doble conteo entre pedidos creados y pagos aprobados.

## Casos límite

- Reentrega de `order.paid`: se ignora.
- `order.paid` sin `total` o `currency`: timeline sí, métrica no.
- `order.cancelled` después de `order.paid`: ambos aparecen en el timeline; no se resta el pago aprobado.
- Evento malformado: se descarta y se confirma.
- Reinicio con offsets pendientes: se reprocesa de forma idempotente.

## Fuera de alcance

- Consumir `payments.events` directamente.
- Escribir pedidos, pagos, stock o cuentas.
- Reembolsos y conciliación.
- Cambiar el contrato HTTP existente más allá de agregar campos a las métricas.
- Declarar topics o topología.

## Criterios de finalización

- Todos los RF con test automatizado en verde y `./mvnw verify` en verde.
- Migración Flyway con `paid_orders_count` y `paid_total_amount`.
- Demo: `order.placed`, `order.paid` y `order.cancelled` aparecen en el timeline; las métricas separan pedidos creados de pagos aprobados; una reentrega no infla los números.

## Dudas abiertas

Ninguna.

## Decisiones resueltas

- Las métricas conservan `orders_count`/`total_amount` de `order.placed` y agregan `paid_orders_count`/`paid_total_amount` de `order.paid`.
- La analítica consume solo `orders.events`; no se acopla a `payments.events`.
- `order.cancelled` no resta montos aprobados.
