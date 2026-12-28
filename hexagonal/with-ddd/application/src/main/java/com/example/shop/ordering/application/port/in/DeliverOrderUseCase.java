package com.example.shop.ordering.application.port.in;

import com.example.shop.ordering.application.view.OrderView;

/** Ghi nhận khách đã nhận hàng. */
public interface DeliverOrderUseCase {

    OrderView deliver(DeliverOrderCommand command);

    record DeliverOrderCommand(String orderNumber) {}
}
