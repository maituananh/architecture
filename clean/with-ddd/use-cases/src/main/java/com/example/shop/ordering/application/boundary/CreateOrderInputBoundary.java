package com.example.shop.ordering.application.boundary;

import com.example.shop.ordering.application.model.OrderOutput;
import com.example.shop.ordering.domain.Address;

/** Tạo một đơn nháp, chưa có dòng nào. */
public interface CreateOrderInputBoundary {

    OrderOutput createOrder(CreateOrderInput command);

    record CreateOrderInput(String customerEmail, Address shippingAddress) {}
}
