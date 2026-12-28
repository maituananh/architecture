package com.example.shop.ordering.application.service;

import com.example.shop.inventory.api.InventoryApi;
import com.example.shop.ordering.application.port.in.ShipOrderUseCase;
import com.example.shop.ordering.application.port.out.OrderRepository;
import com.example.shop.application.TransactionRunner;
import com.example.shop.ordering.application.view.OrderView;
import com.example.shop.ordering.domain.Order;
import com.example.shop.ordering.domain.OrderStatus;
import com.example.shop.ordering.domain.InvalidOrderStateException;
import com.example.shop.ordering.domain.OrderNotFoundException;

public class ShipOrderService implements ShipOrderUseCase {

    private final OrderRepository orders;
    private final InventoryApi inventory;
    private final TransactionRunner transaction;

    public ShipOrderService(
            OrderRepository orders,
            InventoryApi inventory,
            TransactionRunner transaction) {
        this.orders = orders;
        this.inventory = inventory;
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
                    inventory.deduct(StockRequests.from(order));
                    order.setStatus(OrderStatus.SHIPPED);
                    orders.save(order);
                    return OrderView.from(order);
                });
    }
}
