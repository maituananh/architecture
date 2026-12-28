package com.example.shop.usecases.interactor;

import com.example.shop.usecases.boundary.DeliverOrderInputBoundary;
import com.example.shop.usecases.gateway.OrderGateway;
import com.example.shop.usecases.gateway.TransactionRunner;
import com.example.shop.usecases.model.OrderOutput;
import com.example.shop.entities.Order;
import com.example.shop.entities.OrderStatus;
import com.example.shop.entities.exception.InvalidOrderStateException;
import com.example.shop.entities.exception.OrderNotFoundException;

public class DeliverOrderInteractor implements DeliverOrderInputBoundary {

    private final OrderGateway orders;
    private final TransactionRunner transaction;

    public DeliverOrderInteractor(
            OrderGateway orders,
            TransactionRunner transaction) {
        this.orders = orders;
        this.transaction = transaction;
    }

    @Override
    public OrderOutput deliver(DeliverOrderInput command) {
        return transaction.call(
                () -> {
                    Order order =
                            orders.findByNumberForUpdate(command.orderNumber())
                                    .orElseThrow(
                                            () ->
                                                    new OrderNotFoundException(
                                                            command.orderNumber()));
                    if (order.getStatus() != OrderStatus.SHIPPED) {
                        throw new InvalidOrderStateException(
                                "giao xong", order.getOrderNumber(), order.getStatus());
                    }
                    order.setStatus(OrderStatus.DELIVERED);
                    orders.save(order);
                    return OrderOutput.from(order);
                });
    }
}
