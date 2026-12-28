package com.example.shop.usecases.boundary;

import com.example.shop.usecases.model.OrderOutput;

/** Xuất giao một đơn đã xác nhận: hàng rời kho. */
public interface ShipOrderInputBoundary {

    OrderOutput ship(ShipOrderInput command);

    record ShipOrderInput(String orderNumber) {}
}
