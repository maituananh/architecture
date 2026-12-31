package com.example.shop.repository;

import com.example.shop.dto.OrderSummaryResponse;
import com.example.shop.entity.Order;
import com.example.shop.entity.OrderLine;
import com.example.shop.entity.OrderStatus;
import com.example.shop.entity.ShippingAddress;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class OrderRepository {

    private final JdbcClient jdbc;

    public OrderRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public long nextOrderSequence() {
        return jdbc.sql("select nextval('order_number_seq')").query(Long.class).single();
    }

    public Optional<Order> findById(String orderNumber) {
        return load("select * from orders where order_number = ?", orderNumber);
    }

    /**
     * Khoá đơn cho đến hết transaction. Request khác muốn khoá cùng đơn phải chờ.
     *
     * <p>Các dòng được đọc bằng câu thứ hai, SAU khi đã giữ khoá, nên là bản mới nhất.
     */
    public Optional<Order> findForUpdate(String orderNumber) {
        return load("select * from orders where order_number = ? for update", orderNumber);
    }

    /** Thêm đơn mới, hoặc ghi đè đơn và các dòng nếu version chưa đổi kể từ lúc đọc. */
    public Order save(Order order) {
        if (order.getVersion() == null) {
            insert(order);
            order.setVersion(0);
        } else {
            update(order);
            order.setVersion(order.getVersion() + 1);
        }
        replaceLines(order);
        return order;
    }

    public Page<OrderSummaryResponse> findSummaries(OrderStatus status, Pageable pageable) {
        String where = " where (cast(:status as varchar) is null or o.status = :status)";
        String statusName = status == null ? null : status.name();
        List<OrderSummaryResponse> items =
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
                        .param("size", pageable.getPageSize())
                        .param("offset", pageable.getOffset())
                        .query(
                                (rs, row) ->
                                        new OrderSummaryResponse(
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
        return new PageImpl<>(items, pageable, total);
    }

    private Optional<Order> load(String sql, String orderNumber) {
        return jdbc.sql(sql).param(orderNumber).query(this::toOrder).optional();
    }

    private Order toOrder(ResultSet rs, int row) throws SQLException {
        List<OrderLine> lines = new ArrayList<>();
        Order order =
                new Order(
                        rs.getString("order_number"),
                        OrderStatus.valueOf(rs.getString("status")),
                        rs.getString("customer_email"),
                        new ShippingAddress(
                                rs.getString("recipient_name"),
                                rs.getString("phone"),
                                rs.getString("street"),
                                rs.getString("city")),
                        lines,
                        rs.getLong("total"),
                        rs.getString("payment_reference"),
                        rs.getObject("created_at", OffsetDateTime.class).toInstant(),
                        rs.getLong("version"));
        lines.addAll(
                jdbc.sql("select * from order_lines where order_number = ? order by id")
                        .param(order.getOrderNumber())
                        .query(
                                (line, number) ->
                                        new OrderLine(
                                                order,
                                                line.getString("sku"),
                                                line.getString("product_name"),
                                                line.getLong("unit_price"),
                                                line.getInt("quantity")))
                        .list());
        return order;
    }

    private void insert(Order order) {
        ShippingAddress address = order.getShippingAddress();
        jdbc.sql(
                        """
                        insert into orders (order_number, status, customer_email, recipient_name,
                            phone, street, city, total, payment_reference, created_at, version)
                        values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0)
                        """)
                .params(
                        order.getOrderNumber(),
                        order.getStatus().name(),
                        order.getCustomerEmail(),
                        address.recipientName(),
                        address.phone(),
                        address.street(),
                        address.city(),
                        order.getTotal(),
                        order.getPaymentReference(),
                        order.getCreatedAt().atOffset(ZoneOffset.UTC))
                .update();
    }

    private void update(Order order) {
        int updated =
                jdbc.sql(
                                """
                                update orders set status = ?, total = ?, payment_reference = ?,
                                    version = version + 1
                                where order_number = ? and version = ?
                                """)
                        .params(
                                order.getStatus().name(),
                                order.getTotal(),
                                order.getPaymentReference(),
                                order.getOrderNumber(),
                                order.getVersion())
                        .update();
        if (updated == 0) {
            throw new OptimisticLockingFailureException(
                    "Đơn " + order.getOrderNumber() + " đã bị người khác sửa.");
        }
    }

    /** Xoá hết rồi thêm lại theo đúng thứ tự trong danh sách. Id mới tăng dần nên thứ tự được giữ. */
    private void replaceLines(Order order) {
        jdbc.sql("delete from order_lines where order_number = ?")
                .param(order.getOrderNumber())
                .update();
        for (OrderLine line : order.getLines()) {
            jdbc.sql(
                            """
                            insert into order_lines (order_number, sku, product_name, unit_price, quantity)
                            values (?, ?, ?, ?, ?)
                            """)
                    .params(
                            order.getOrderNumber(),
                            line.getSku(),
                            line.getProductName(),
                            line.getUnitPrice(),
                            line.getQuantity())
                    .update();
        }
    }
}
