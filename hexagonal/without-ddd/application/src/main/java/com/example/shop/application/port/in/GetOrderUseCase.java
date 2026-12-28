package com.example.shop.application.port.in;

import com.example.shop.application.view.OrderView;

/** Xem chi tiết một đơn. */
public interface GetOrderUseCase {

    OrderView getOrder(GetOrderQuery query);

    record GetOrderQuery(String orderNumber) {}
}
