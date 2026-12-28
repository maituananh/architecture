package com.example.shop.application.service;

import com.example.shop.application.port.in.DeliverOrderUseCase;
import com.example.shop.application.port.out.OrderRepository;
import com.example.shop.application.port.out.TransactionRunner;
import com.example.shop.application.view.OrderView;
import com.example.shop.domain.Order;
import com.example.shop.domain.OrderStatus;
import com.example.shop.domain.exception.InvalidOrderStateException;
import com.example.shop.domain.exception.OrderNotFoundException;

public class DeliverOrderService implements DeliverOrderUseCase {

    private final OrderRepository orders;
    private final TransactionRunner transaction;

    public DeliverOrderService(
            OrderRepository orders,
            TransactionRunner transaction) {
        this.orders = orders;
        this.transaction = transaction;
    }

    @Override
    public OrderView deliver(DeliverOrderCommand command) {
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
                    return OrderView.from(order);
                });
    }
}
