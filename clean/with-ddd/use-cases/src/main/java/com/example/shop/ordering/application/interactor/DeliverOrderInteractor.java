package com.example.shop.ordering.application.interactor;

import com.example.shop.application.TransactionRunner;
import com.example.shop.ordering.application.boundary.DeliverOrderInputBoundary;
import com.example.shop.ordering.application.gateway.OrderGateway;
import com.example.shop.ordering.application.model.OrderOutput;
import com.example.shop.ordering.domain.Order;

public class DeliverOrderInteractor implements DeliverOrderInputBoundary {

    private final OrderGateway orders;
    private final TransactionRunner transaction;

    public DeliverOrderInteractor(OrderGateway orders, TransactionRunner transaction) {
        this.orders = orders;
        this.transaction = transaction;
    }

    @Override
    public OrderOutput deliver(DeliverOrderInput command) {
        return transaction.call(
                () -> {
                    Order order = Orders.lock(orders, command.orderNumber());
                    order.deliver();
                    return OrderOutput.from(orders.save(order));
                });
    }
}
