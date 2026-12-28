package com.example.shop.ordering.application.service;

import com.example.shop.application.TransactionRunner;
import com.example.shop.inventory.api.InventoryApi;
import com.example.shop.ordering.application.port.in.ShipOrderUseCase;
import com.example.shop.ordering.application.port.out.OrderRepository;
import com.example.shop.ordering.application.view.OrderView;
import com.example.shop.ordering.domain.Order;

public class ShipOrderService implements ShipOrderUseCase {

    private final OrderRepository orders;
    private final InventoryApi inventory;
    private final TransactionRunner transaction;

    public ShipOrderService(
            OrderRepository orders, InventoryApi inventory, TransactionRunner transaction) {
        this.orders = orders;
        this.inventory = inventory;
        this.transaction = transaction;
    }

    @Override
    public OrderView ship(ShipOrderCommand command) {
        return transaction.call(
                () -> {
                    Order order = Orders.lock(orders, command.orderNumber());
                    order.ship();
                    inventory.deduct(StockRequests.from(order));
                    return OrderView.from(orders.save(order));
                });
    }
}
