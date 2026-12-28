package com.example.shop.ordering.application.port.in;

import com.example.shop.ordering.application.view.OrderView;

/** Xem chi tiết một đơn. */
public interface GetOrderUseCase {

    OrderView getOrder(GetOrderQuery query);

    record GetOrderQuery(String orderNumber) {}
}
