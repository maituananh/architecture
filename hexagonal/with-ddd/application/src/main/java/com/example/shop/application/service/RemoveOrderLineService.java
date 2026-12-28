package com.example.shop.application.service;

import com.example.shop.application.port.in.RemoveOrderLineUseCase;
import com.example.shop.application.port.out.OrderRepository;
import com.example.shop.application.port.out.TransactionRunner;
import com.example.shop.application.view.OrderView;
import com.example.shop.domain.Order;
import com.example.shop.domain.OrderStatus;
import com.example.shop.domain.exception.OrderLineNotFoundException;
import com.example.shop.domain.exception.OrderNotEditableException;
import com.example.shop.domain.exception.OrderNotFoundException;

public class RemoveOrderLineService implements RemoveOrderLineUseCase {

    private final OrderRepository orders;
    private final TransactionRunner transaction;

    public RemoveOrderLineService(OrderRepository orders, TransactionRunner transaction) {
        this.orders = orders;
        this.transaction = transaction;
    }

    @Override
    public OrderView removeLine(RemoveOrderLineCommand command) {
        return transaction.call(() -> remove(command));
    }

    private OrderView remove(RemoveOrderLineCommand command) {
        Order order =
                orders.findByNumber(command.orderNumber())
                        .orElseThrow(() -> new OrderNotFoundException(command.orderNumber()));
        if (order.getStatus() != OrderStatus.DRAFT) {
            throw new OrderNotEditableException(order.getOrderNumber());
        }
        boolean removed = order.getLines().removeIf(line -> line.getSku().equals(command.sku()));
        if (!removed) {
            throw new OrderLineNotFoundException(command.orderNumber(), command.sku());
        }
        OrderTotals.recalculate(order);
        orders.save(order);
        return OrderView.from(order);
    }
}
