package com.example.shop.usecases.boundary;

import com.example.shop.usecases.model.OrderOutput;

/** Ghi nhận khách đã nhận hàng. */
public interface DeliverOrderInputBoundary {

    OrderOutput deliver(DeliverOrderInput command);

    record DeliverOrderInput(String orderNumber) {}
}
