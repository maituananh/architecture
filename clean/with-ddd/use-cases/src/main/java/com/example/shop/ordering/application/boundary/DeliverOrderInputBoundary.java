package com.example.shop.ordering.application.boundary;

import com.example.shop.ordering.application.model.OrderOutput;

/** Ghi nhận khách đã nhận hàng. */
public interface DeliverOrderInputBoundary {

    OrderOutput deliver(DeliverOrderInput command);

    record DeliverOrderInput(String orderNumber) {}
}
