package com.example.shop.usecases.interactor;

import com.example.shop.usecases.boundary.ShipOrderInputBoundary;
import com.example.shop.usecases.gateway.OrderGateway;
import com.example.shop.usecases.gateway.TransactionRunner;
import com.example.shop.usecases.model.OrderOutput;
import com.example.shop.entities.Order;
import com.example.shop.entities.OrderStatus;
import com.example.shop.entities.exception.InvalidOrderStateException;
import com.example.shop.entities.exception.OrderNotFoundException;

public class ShipOrderInteractor implements ShipOrderInputBoundary {

    private final OrderGateway orders;
    private final StockOperations stock;
    private final TransactionRunner transaction;

    public ShipOrderInteractor(
            OrderGateway orders,
            StockOperations stock,
            TransactionRunner transaction) {
        this.orders = orders;
        this.stock = stock;
        this.transaction = transaction;
    }

    @Override
    public OrderOutput ship(ShipOrderInput command) {
        return transaction.call(
                () -> {
                    Order order =
                            orders.findByNumberForUpdate(command.orderNumber())
                                    .orElseThrow(
                                            () ->
                                                    new OrderNotFoundException(
                                                            command.orderNumber()));
                    if (order.getStatus() != OrderStatus.CONFIRMED) {
                        throw new InvalidOrderStateException(
                                "xuất giao", order.getOrderNumber(), order.getStatus());
                    }
                    stock.deduct(order);
                    order.setStatus(OrderStatus.SHIPPED);
                    orders.save(order);
                    return OrderOutput.from(order);
                });
    }
}
