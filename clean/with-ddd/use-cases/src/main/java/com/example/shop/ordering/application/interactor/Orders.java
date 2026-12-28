package com.example.shop.ordering.application.interactor;

import com.example.shop.ordering.application.gateway.OrderGateway;
import com.example.shop.ordering.domain.Order;
import com.example.shop.ordering.domain.OrderNotFoundException;
import com.example.shop.ordering.domain.OrderNumber;

/** Lấy đơn, không có thì báo lỗi. */
final class Orders {

    private Orders() {}

    static Order find(OrderGateway orders, String orderNumber) {
        return orders.findByNumber(new OrderNumber(orderNumber))
                .orElseThrow(() -> new OrderNotFoundException(orderNumber));
    }

    /** Như trên, và khoá đơn đến hết transaction. */
    static Order lock(OrderGateway orders, String orderNumber) {
        return orders.findByNumberForUpdate(new OrderNumber(orderNumber))
                .orElseThrow(() -> new OrderNotFoundException(orderNumber));
    }
}
