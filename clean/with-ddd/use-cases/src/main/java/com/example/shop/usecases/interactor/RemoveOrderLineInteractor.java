package com.example.shop.usecases.interactor;

import com.example.shop.usecases.boundary.RemoveOrderLineInputBoundary;
import com.example.shop.usecases.gateway.OrderGateway;
import com.example.shop.usecases.gateway.TransactionRunner;
import com.example.shop.usecases.model.OrderOutput;
import com.example.shop.entities.Order;
import com.example.shop.entities.OrderStatus;
import com.example.shop.entities.exception.OrderLineNotFoundException;
import com.example.shop.entities.exception.OrderNotEditableException;
import com.example.shop.entities.exception.OrderNotFoundException;

public class RemoveOrderLineInteractor implements RemoveOrderLineInputBoundary {

    private final OrderGateway orders;
    private final TransactionRunner transaction;

    public RemoveOrderLineInteractor(OrderGateway orders, TransactionRunner transaction) {
        this.orders = orders;
        this.transaction = transaction;
    }

    @Override
    public OrderOutput removeLine(RemoveOrderLineInput command) {
        return transaction.call(() -> remove(command));
    }

    private OrderOutput remove(RemoveOrderLineInput command) {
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
        return OrderOutput.from(order);
    }
}
