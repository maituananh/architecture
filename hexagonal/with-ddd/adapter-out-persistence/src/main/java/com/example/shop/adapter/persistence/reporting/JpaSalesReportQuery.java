package com.example.shop.adapter.persistence.reporting;

import com.example.shop.reporting.application.port.out.SalesReportQuery;
import com.example.shop.reporting.application.view.SalesReportRow;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Một câu SQL đọc thẳng bảng của cả hai context (case D19). Chỉ đọc: việc ghi vẫn phải đi qua
 * aggregate của từng context.
 *
 * <p>Bản không DDD không có báo cáo này.
 */
@Component
class JpaSalesReportQuery implements SalesReportQuery {

    // Tên lấy từ sản phẩm hiện tại, nên đổi tên không tách báo cáo thành hai dòng.
    private static final String SQL =
            """
            select l.sku,
                   p.name,
                   cast(sum(l.quantity) as bigint),
                   cast(sum(l.unit_price * l.quantity) as bigint),
                   s.on_hand
            from ordering.orders o
            join ordering.order_lines l on l.order_number = o.order_number
            join inventory.products p on p.sku = l.sku
            join inventory.stock_items s on s.sku = l.sku
            where o.status in ('CONFIRMED', 'SHIPPED', 'DELIVERED')
              and o.created_at >= :from
              and o.created_at < :to
            group by l.sku, p.name, s.on_hand
            order by 4 desc, l.sku
            """;

    private final EntityManager entityManager;

    JpaSalesReportQuery(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public List<SalesReportRow> find(Instant from, Instant to) {
        List<?> rows =
                entityManager
                        .createNativeQuery(SQL)
                        .setParameter("from", from)
                        .setParameter("to", to)
                        .getResultList();
        return rows.stream().map(row -> toRow((Object[]) row)).toList();
    }

    private static SalesReportRow toRow(Object[] columns) {
        return new SalesReportRow(
                (String) columns[0],
                (String) columns[1],
                ((Number) columns[2]).longValue(),
                ((Number) columns[3]).longValue(),
                ((Number) columns[4]).longValue());
    }
}
