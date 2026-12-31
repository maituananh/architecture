package com.example.shop.infrastructure.persistence;

import com.example.shop.domain.model.Order;
import com.example.shop.domain.model.OrderLine;
import com.example.shop.domain.model.OrderStatus;
import com.example.shop.domain.model.ShippingAddress;
import com.example.shop.domain.service.ConcurrentModificationException;
import com.example.shop.domain.service.OrderRepository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/**
 * Repository viết bằng JdbcClient. Mọi chuyện riêng của SQL dừng lại ở đây, use case chỉ thấy {@link Order}.
 */
@Repository
class JdbcOrderRepository implements OrderRepository {

    private final JdbcClient jdbc;

    JdbcOrderRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<Order> findByNumber(String orderNumber) {
        return load("select * from orders where order_number = ?", orderNumber);
    }

    @Override
    public Optional<Order> findByNumberForUpdate(String orderNumber) {
        // Các dòng được đọc bằng câu thứ hai, SAU khi đã giữ khoá, nên là bản mới nhất.
        return load("select * from orders where order_number = ? for update", orderNumber);
    }

    @Override
    public void save(Order order) {
        try {
            if (order.getVersion() == null) {
                insert(order);
                order.setVersion(0L);
            } else {
                update(order);
                order.setVersion(order.getVersion() + 1);
            }
            replaceLines(order);
        } catch (ConcurrencyFailureException | DataIntegrityViolationException e) {
            throw new ConcurrentModificationException(
                    "Đơn " + order.getOrderNumber() + " vừa bị người khác sửa.", e);
        }
    }

    private Optional<Order> load(String sql, String orderNumber) {
        return jdbc.sql(sql).param(orderNumber).query(this::toOrder).optional();
    }

    private Order toOrder(ResultSet rs, int row) throws SQLException {
        String orderNumber = rs.getString("order_number");
        List<OrderLine> lines =
                jdbc.sql("select * from order_lines where order_number = ? order by id")
                        .param(orderNumber)
                        .query(
                                (line, number) ->
                                        new OrderLine(
                                                line.getString("sku"),
                                                line.getString("product_name"),
                                                line.getLong("unit_price"),
                                                line.getInt("quantity")))
                        .list();
        return new Order(
                orderNumber,
                rs.getString("customer_email"),
                new ShippingAddress(
                        rs.getString("recipient_name"),
                        rs.getString("phone"),
                        rs.getString("street"),
                        rs.getString("city")),
                rs.getObject("created_at", OffsetDateTime.class).toInstant(),
                lines,
                OrderStatus.valueOf(rs.getString("status")),
                rs.getLong("total"),
                rs.getString("payment_reference"),
                rs.getLong("version"));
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
            throw new ConcurrentModificationException(
                    "Đơn " + order.getOrderNumber() + " đã bị người khác sửa.", null);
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
