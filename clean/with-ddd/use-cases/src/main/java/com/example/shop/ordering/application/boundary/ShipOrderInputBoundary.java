package com.example.shop.ordering.application.boundary;

import com.example.shop.ordering.application.model.OrderOutput;

/** Xuất giao một đơn đã xác nhận: hàng rời kho. */
public interface ShipOrderInputBoundary {

    OrderOutput ship(ShipOrderInput command);

    record ShipOrderInput(String orderNumber) {}
}
