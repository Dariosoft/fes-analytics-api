package com.friendlyeshop.analytics.repository;

import com.friendlyeshop.analytics.model.SalesMetric;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SalesMetricsRepository extends JpaRepository<SalesMetric, SalesMetric.SalesMetricId> {

    @Modifying
    @Query(value = """
            INSERT INTO sales_metrics (tenant_id, currency, orders_count, total_amount, updated_at)
            VALUES (:tenantId, :currency, 1, :total, NOW())
            ON CONFLICT (tenant_id, currency) DO UPDATE
            SET orders_count = sales_metrics.orders_count + 1,
                total_amount = sales_metrics.total_amount + EXCLUDED.total_amount,
                updated_at = NOW()
            """, nativeQuery = true)
    int increment(@Param("tenantId") UUID tenantId,
                  @Param("currency") String currency,
                  @Param("total") BigDecimal total);

    @Modifying
    @Query(value = """
            INSERT INTO sales_metrics
                (tenant_id, currency, paid_orders_count, paid_total_amount, updated_at)
            VALUES (:tenantId, :currency, 1, :total, NOW())
            ON CONFLICT (tenant_id, currency) DO UPDATE
            SET paid_orders_count = sales_metrics.paid_orders_count + 1,
                paid_total_amount = sales_metrics.paid_total_amount + EXCLUDED.paid_total_amount,
                updated_at = NOW()
            """, nativeQuery = true)
    int incrementPaid(@Param("tenantId") UUID tenantId,
                      @Param("currency") String currency,
                      @Param("total") BigDecimal total);

    @Query("SELECT metric FROM SalesMetric metric WHERE metric.id.tenantId = :tenantId "
            + "ORDER BY metric.id.currency ASC")
    List<SalesMetric> findByTenantIdOrderByCurrencyAsc(@Param("tenantId") UUID tenantId);
}
