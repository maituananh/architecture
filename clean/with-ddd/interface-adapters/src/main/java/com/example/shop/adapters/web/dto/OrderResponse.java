package com.example.shop.adapters.web.dto;

import com.example.shop.ordering.application.model.OrderOutput;
import com.example.shop.ordering.domain.Address;
import com.example.shop.ordering.domain.OrderStatus;
import java.time.Instant;
import java.util.List;

/**
 * View model: đơn hàng theo hình dạng mà client HTTP nhận.
 *
 * <p>Hiện giống hệt {@link OrderOutput}. Nó đáng có khi hai bên cần đổi khác nhau, ví dụ web muốn tiền
 * đã định dạng còn use case vẫn trả số.
 */
public record OrderResponse(
        String orderNumber,
        OrderStatus status,
        String customerEmail,
        Address shippingAddress,
        List<OrderOutput.Line> lines,
        long total,
        String paymentReference,
        long version,
        Instant createdAt) {

    public static OrderResponse from(OrderOutput order) {
        return new OrderResponse(
                order.orderNumber(),
                order.status(),
                order.customerEmail(),
                order.shippingAddress(),
                order.lines(),
                order.total(),
                order.paymentReference(),
                order.version(),
                order.createdAt());
    }
}
