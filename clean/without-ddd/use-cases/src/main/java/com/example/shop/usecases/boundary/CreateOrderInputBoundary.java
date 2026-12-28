package com.example.shop.usecases.boundary;

import com.example.shop.usecases.model.OrderOutput;
import com.example.shop.entities.ShippingAddress;

/** Tạo một đơn nháp, chưa có dòng nào. */
public interface CreateOrderInputBoundary {

    OrderOutput createOrder(CreateOrderInput command);

    record CreateOrderInput(String customerEmail, ShippingAddress shippingAddress) {}
}
