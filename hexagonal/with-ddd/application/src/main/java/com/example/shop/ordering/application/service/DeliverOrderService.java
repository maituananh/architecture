package com.example.shop.ordering.application.service;

import com.example.shop.application.TransactionRunner;
import com.example.shop.ordering.application.port.in.DeliverOrderUseCase;
import com.example.shop.ordering.application.port.out.OrderRepository;
import com.example.shop.ordering.application.view.OrderView;
import com.example.shop.ordering.domain.Order;

public class DeliverOrderService implements DeliverOrderUseCase {

    private final OrderRepository orders;
    private final TransactionRunner transaction;

    public DeliverOrderService(OrderRepository orders, TransactionRunner transaction) {
        this.orders = orders;
        this.transaction = transaction;
    }

    @Override
    public OrderView deliver(DeliverOrderCommand command) {
        return transaction.call(
                () -> {
                    Order order = Orders.lock(orders, command.orderNumber());
                    order.deliver();
                    return OrderView.from(orders.save(order));
                });
    }
}
