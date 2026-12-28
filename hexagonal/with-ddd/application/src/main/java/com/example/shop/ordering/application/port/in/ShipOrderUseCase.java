package com.example.shop.ordering.application.port.in;

import com.example.shop.ordering.application.view.OrderView;

/** Xuất giao một đơn đã xác nhận: hàng rời kho. */
public interface ShipOrderUseCase {

    OrderView ship(ShipOrderCommand command);

    record ShipOrderCommand(String orderNumber) {}
}
