# Plan 002 — Timeline y métricas de pagos aprobados

## Enfoque
El timeline ya proyecta cualquier evento de `orders.events`. Se agregan métricas de pagos
aprobados separadas de los pedidos creados, con migración Flyway e idempotencia por consumer group.

## Persistencia (RF-5, RF-6, RF-10)
- `V2__add_paid_metrics.sql`: agrega `paid_orders_count BIGINT NOT NULL DEFAULT 0` y
  `paid_total_amount NUMERIC(19,2) NOT NULL DEFAULT 0` a `sales_metrics`.
- `model/SalesMetric` suma `paidOrdersCount` y `paidTotalAmount`.
- `repository/SalesMetricsRepository` suma `incrementPaid(tenantId, currency, total)` con upsert.

## Proyecciones (RF-1–RF-9)
- `messaging/kafka/listener/OrderTimelineListener` se mantiene: proyecta `order.placed`,
  `order.paid` y `order.cancelled` idempotente por `eventId`.
- `messaging/kafka/listener/SalesMetricsListener`: atiende `order.placed` (métricas de pedidos) y
  `order.paid` (métricas de pagos); ignora `order.cancelled` sin advertir; exige `total`/`currency`
  para `order.paid` (RF-8).
- `service/MetricsService`: `recordOrderPlaced` y `recordOrderPaid`, ambos con
  `processed_events` y `CONSUMER_GROUP = analytics.metrics` (RF-6, RF-7).

## Consulta (RF-10, RF-11)
- `model/dto/out/SalesMetricResponse` agrega `paidOrdersCount` y `paidTotalAmount`.
- `MetricsController`/`MetricsService.findMetrics` no cambian de ruta.
- Se conservan `/analytics`, Actuator y envs.

## Pruebas
- `MetricsServiceTest` (alta, pagos, idempotencia), `SalesMetricsListenerTest` (placed, paid,
  cancelled, sin total), `OrderTimelineListenerTest` (paid/cancelled), `MetricsControllerTest`
  (campos nuevos) y `OrderEventCodecTest`.
- `./mvnw verify`.
