package com.example.shop.notification.application.port.in;

import com.example.shop.ordering.api.OrderConfirmedNotice;

/** Báo cho khách biết đơn đã được xác nhận. */
public interface SendOrderConfirmationUseCase {

    void send(OrderConfirmedNotice notice);
}
