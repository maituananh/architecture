package com.example.shop.usecases.boundary;

/** Xem chi tiết một đơn. */
public interface GetOrderInputBoundary {

    void getOrder(GetOrderInput input, GetOrderOutputBoundary output);

    record GetOrderInput(String orderNumber) {}
}
