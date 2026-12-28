package com.example.shop.application.port.in;

import com.example.shop.application.view.OrderView;

/** Ghi nhận khách đã nhận hàng. */
public interface DeliverOrderUseCase {

    OrderView deliver(DeliverOrderCommand command);

    record DeliverOrderCommand(String orderNumber) {}
}
