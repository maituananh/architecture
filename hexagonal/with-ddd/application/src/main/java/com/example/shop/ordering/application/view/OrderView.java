package com.example.shop.ordering.application.view;

import com.example.shop.ordering.domain.Order;
import com.example.shop.ordering.domain.OrderLine;
import com.example.shop.ordering.domain.OrderStatus;
import com.example.shop.ordering.domain.ShippingAddress;
import java.time.Instant;
import java.util.List;

/**
 * Đơn hàng để xem.
 *
 * <p>Use case trả về bản chép này thay vì {@link Order}, để bên ngoài không cầm được object mà nó có
 * thể sửa.
 */
public record OrderView(
        String orderNumber,
        OrderStatus status,
        String customerEmail,
        ShippingAddress shippingAddress,
        List<Line> lines,
        long total,
        String paymentReference,
        long version,
        Instant createdAt) {

    public record Line(String sku, String productName, long unitPrice, int quantity, long lineTotal) {

        private static Line from(OrderLine line) {
            return new Line(
                    line.getSku(),
                    line.getProductName(),
                    line.getUnitPrice(),
                    line.getQuantity(),
                    line.getUnitPrice() * line.getQuantity());
        }
    }

    public static OrderView from(Order order) {
        return new OrderView(
                order.getOrderNumber(),
                order.getStatus(),
                order.getCustomerEmail(),
                order.getShippingAddress(),
                order.getLines().stream().map(Line::from).toList(),
                order.getTotal(),
                order.getPaymentReference(),
                order.getVersion(),
                order.getCreatedAt());
    }
}
