package com.example.shop.ordering.application.service;

import com.example.shop.ordering.application.port.in.DeliverOrderUseCase;
import com.example.shop.ordering.application.port.out.OrderRepository;
import com.example.shop.application.TransactionRunner;
import com.example.shop.ordering.application.view.OrderView;
import com.example.shop.ordering.domain.Order;
import com.example.shop.ordering.domain.OrderStatus;
import com.example.shop.ordering.domain.InvalidOrderStateException;
import com.example.shop.ordering.domain.OrderNotFoundException;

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
