# Tasks 002 — Timeline y métricas de pagos

- [ ] T1. Crear `V2__add_paid_metrics.sql` y ampliar `SalesMetric` (RF-5, RF-10). Done when: `./mvnw -q test` valida el esquema.
- [ ] T2. Agregar `incrementPaid` y `MetricsService.recordOrderPaid` (RF-5–RF-7). Done when: pagos aprobados incrementan sin doble conteo.
- [ ] T3. Extender `SalesMetricsListener` para `order.paid` y `order.cancelled` (RF-2–RF-8). Done when: placed/paid/cancelled se comportan según spec.
- [ ] T4. Extender `SalesMetricResponse` y pruebas de controllers (RF-10, RF-11). Done when: JSON incluye los campos nuevos.
- [ ] T5. Cubrir timeline con `order.paid`/`order.cancelled` y `./mvnw verify` (RF-1, RF-3, RF-4, RF-9). Done when: verify en verde.
