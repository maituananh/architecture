package com.example.shop.dto;

import com.example.shop.entity.Order;
import com.example.shop.entity.OrderLine;
import com.example.shop.entity.OrderStatus;
import java.time.Instant;
import java.util.List;

/**
 * Đơn hàng khi trả ra ngoài API.
 *
 * <p>Class mẫu của khái niệm DTO (chương 8): chỉ chở dữ liệu. Tách khỏi entity {@code Order} để JSON trả ra không đi
 * theo hình dạng của bảng.
 */
public record OrderResponse(
        String orderNumber,
        OrderStatus status,
        String customerEmail,
        ShippingAddressDto shippingAddress,
        List<Line> lines,
        long total,
        String paymentReference,
        long version,
        Instant createdAt) {

    public record Line(String sku, String productName, long unitPrice, int quantity, long lineTotal) {

        static Line from(OrderLine line) {
            return new Line(
                    line.getSku(),
                    line.getProductName(),
                    line.getUnitPrice(),
                    line.getQuantity(),
                    line.getUnitPrice() * line.getQuantity());
        }
    }

    public static OrderResponse from(Order order) {
        return new OrderResponse(
                order.getOrderNumber(),
                order.getStatus(),
                order.getCustomerEmail(),
                ShippingAddressDto.from(order.getShippingAddress()),
                order.getLines().stream().map(Line::from).toList(),
                order.getTotal(),
                order.getPaymentReference(),
                order.getVersion(),
                order.getCreatedAt());
    }
}
