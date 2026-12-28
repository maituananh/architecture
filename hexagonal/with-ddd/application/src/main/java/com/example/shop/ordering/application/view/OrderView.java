package com.example.shop.ordering.application.view;

import com.example.shop.ordering.domain.Address;
import com.example.shop.ordering.domain.Order;
import com.example.shop.ordering.domain.OrderLine;
import com.example.shop.ordering.domain.OrderStatus;
import com.example.shop.ordering.domain.PromotionCode;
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
        Address shippingAddress,
        List<Line> lines,
        String promotionCode,
        long subtotal,
        long discount,
        long total,
        String paymentReference,
        long version,
        Instant createdAt) {

    public record Line(String sku, String productName, long unitPrice, int quantity, long lineTotal) {

        private static Line from(OrderLine line) {
            return new Line(
                    line.sku().value(),
                    line.productName(),
                    line.unitPrice().amount(),
                    Math.toIntExact(line.quantity().value()),
                    line.lineTotal().amount());
        }
    }

    /** Chỉ dùng cho đơn đã lưu, tức là đã có version. */
    public static OrderView from(Order order) {
        return new OrderView(
                order.number().value(),
                order.status(),
                order.customerEmail().value(),
                order.shippingAddress(),
                order.lines().stream().map(Line::from).toList(),
                order.promotionCode().map(PromotionCode::value).orElse(null),
                order.subtotal().amount(),
                order.discount().amount(),
                order.total().amount(),
                order.paymentReference(),
                order.version(),
                order.createdAt());
    }
}
