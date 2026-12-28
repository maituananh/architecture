package com.example.shop.application.service;

import com.example.shop.application.port.in.ShipOrderUseCase;
import com.example.shop.application.port.out.OrderRepository;
import com.example.shop.application.port.out.TransactionRunner;
import com.example.shop.application.view.OrderView;
import com.example.shop.domain.Order;
import com.example.shop.domain.OrderStatus;
import com.example.shop.domain.exception.InvalidOrderStateException;
import com.example.shop.domain.exception.OrderNotFoundException;

public class ShipOrderService implements ShipOrderUseCase {

    private final OrderRepository orders;
    private final StockOperations stock;
    private final TransactionRunner transaction;

    public ShipOrderService(
            OrderRepository orders,
            StockOperations stock,
            TransactionRunner transaction) {
        this.orders = orders;
        this.stock = stock;
        this.transaction = transaction;
    }

    @Override
    public OrderView ship(ShipOrderCommand command) {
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
                    return OrderView.from(order);
                });
    }
}
