package com.example.shop.ordering.application.service;

import com.example.shop.ordering.api.OrderCancelledNotice;
import com.example.shop.ordering.api.OrderConfirmedNotice;
import com.example.shop.ordering.api.OrderNotice;
import com.example.shop.ordering.application.port.out.OrderNoticePublisher;
import com.example.shop.ordering.domain.Order;
import com.example.shop.ordering.domain.OrderCancelled;
import com.example.shop.ordering.domain.OrderConfirmed;
import com.example.shop.ordering.domain.OrderEvent;

/**
 * Đổi Domain Event (của riêng Ordering) thành Integration Event (cho bên ngoài). Gọi ngay trong
 * transaction; bên nhận tự chờ commit xong mới làm.
 */
final class OrderNotices {

    private OrderNotices() {}

    static void publishEventsOf(Order order, OrderNoticePublisher publisher) {
        order.pullEvents().forEach(event -> publisher.publish(toNotice(event)));
    }

    private static OrderNotice toNotice(OrderEvent event) {
        return switch (event) {
            case OrderConfirmed confirmed ->
                    new OrderConfirmedNotice(
                            confirmed.orderNumber().value(),
                            confirmed.customerEmail().value(),
                            confirmed.total().amount());
            case OrderCancelled cancelled ->
                    new OrderCancelledNotice(
                            cancelled.orderNumber().value(), cancelled.customerEmail().value());
        };
    }
}
