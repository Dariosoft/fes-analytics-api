ALTER TABLE sales_metrics
    ADD COLUMN paid_orders_count BIGINT NOT NULL DEFAULT 0,
    ADD COLUMN paid_total_amount NUMERIC(19, 2) NOT NULL DEFAULT 0;
