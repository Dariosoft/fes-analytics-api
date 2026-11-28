# UML 002 — analytics-api

## Secuencia

```mermaid
sequenceDiagram
  participant K as Kafka orders.events
  participant TL as OrderTimelineListener
  participant ML as SalesMetricsListener
  participant TS as TimelineService
  participant MS as MetricsService
  participant DB as analytics
  K->>TL: order.placed / order.paid / order.cancelled
  TL->>TS: project(event)
  TS->>DB: insert order_timeline (idempotente)
  K->>ML: order.placed / order.paid
  ML->>MS: recordOrderPlaced / recordOrderPaid
  MS->>DB: processed_events + sales_metrics
```

## Estructura

```mermaid
classDiagram
  class OrderTimelineListener
  class SalesMetricsListener
  class TimelineService
  class MetricsService
  class OrderTimelineRepository
  class SalesMetricsRepository
  class ProcessedEventRepository
  class SalesMetric
  OrderTimelineListener --> TimelineService
  SalesMetricsListener --> MetricsService
  TimelineService --> OrderTimelineRepository
  MetricsService --> SalesMetricsRepository
  MetricsService --> ProcessedEventRepository
  SalesMetricsRepository --> SalesMetric
```
