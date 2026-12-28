package com.example.shop.ordering.application.boundary;

/** Xem chi tiết một đơn. */
public interface GetOrderInputBoundary {

    void getOrder(GetOrderInput input, GetOrderOutputBoundary output);

    record GetOrderInput(String orderNumber) {}
}
