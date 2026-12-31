package com.example.shop.adapters.persistence;

import com.example.shop.entities.OrderStatus;
import com.example.shop.usecases.gateway.OrderSummaryGateway;
import com.example.shop.usecases.model.OrderSummaryOutput;
import com.example.shop.usecases.model.PageResult;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/** Đường đọc riêng: lấy thẳng các cột cần hiển thị, không dựng Order nào. */
@Component
class JdbcOrderSummaryGateway implements OrderSummaryGateway {

    private final JdbcClient jdbc;

    JdbcOrderSummaryGateway(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public PageResult<OrderSummaryOutput> find(OrderStatus status, int page, int size) {
        String where = " where (cast(:status as varchar) is null or o.status = :status)";
        String statusName = status == null ? null : status.name();
        List<OrderSummaryOutput> items =
                jdbc.sql(
                                """
                                select o.order_number, o.status, o.total, o.created_at,
                                       (select count(*) from order_lines l
                                         where l.order_number = o.order_number) as line_count
                                from orders o
                                """
                                        + where
                                        + " order by o.order_number desc limit :size offset :offset")
                        .param("status", statusName)
                        .param("size", size)
                        .param("offset", (long) page * size)
                        .query(
                                (rs, row) ->
                                        new OrderSummaryOutput(
                                                rs.getString("order_number"),
                                                OrderStatus.valueOf(rs.getString("status")),
                                                rs.getLong("total"),
                                                rs.getInt("line_count"),
                                                rs.getObject("created_at", OffsetDateTime.class)
                                                        .toInstant()))
                        .list();
        long total =
                jdbc.sql("select count(*) from orders o" + where)
                        .param("status", statusName)
                        .query(Long.class)
                        .single();
        return new PageResult<>(items, page, size, total);
    }
}
