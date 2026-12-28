package com.example.shop.adapter.web.dto;

import com.example.shop.ordering.application.view.OrderView;
import com.example.shop.ordering.domain.Address;
import com.example.shop.ordering.domain.OrderStatus;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import java.util.List;

/** Đơn hàng trả về cho client. subtotal và discount chỉ có khi đơn dùng mã khuyến mãi. */
public record OrderResponse(
        String orderNumber,
        OrderStatus status,
        String customerEmail,
        Address shippingAddress,
        List<OrderView.Line> lines,
        @JsonInclude(JsonInclude.Include.NON_NULL) Long subtotal,
        @JsonInclude(JsonInclude.Include.NON_NULL) Long discount,
        long total,
        String paymentReference,
        long version,
        Instant createdAt) {

    public static OrderResponse from(OrderView order) {
        boolean promoted = order.promotionCode() != null;
        return new OrderResponse(
                order.orderNumber(),
                order.status(),
                order.customerEmail(),
                order.shippingAddress(),
                order.lines(),
                promoted ? order.subtotal() : null,
                promoted ? order.discount() : null,
                order.total(),
                order.paymentReference(),
                order.version(),
                order.createdAt());
    }
}
