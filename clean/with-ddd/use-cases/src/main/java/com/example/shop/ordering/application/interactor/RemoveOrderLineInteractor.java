package com.example.shop.ordering.application.interactor;

import com.example.shop.application.TransactionRunner;
import com.example.shop.ordering.application.boundary.RemoveOrderLineInputBoundary;
import com.example.shop.ordering.application.gateway.OrderGateway;
import com.example.shop.ordering.application.model.OrderOutput;
import com.example.shop.ordering.domain.Order;
import com.example.shop.sharedkernel.Sku;

public class RemoveOrderLineInteractor implements RemoveOrderLineInputBoundary {

    private final OrderGateway orders;
    private final TransactionRunner transaction;

    public RemoveOrderLineInteractor(OrderGateway orders, TransactionRunner transaction) {
        this.orders = orders;
        this.transaction = transaction;
    }

    @Override
    public OrderOutput removeLine(RemoveOrderLineInput command) {
        return transaction.call(
                () -> {
                    Order order = Orders.find(orders, command.orderNumber());
                    order.removeLine(new Sku(command.sku()));
                    return OrderOutput.from(orders.save(order));
                });
    }
}
