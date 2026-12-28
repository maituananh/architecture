package com.example.shop.ordering.application.interactor;

import com.example.shop.application.TransactionRunner;
import com.example.shop.inventory.api.InventoryApi;
import com.example.shop.ordering.application.boundary.ShipOrderInputBoundary;
import com.example.shop.ordering.application.gateway.OrderGateway;
import com.example.shop.ordering.application.model.OrderOutput;
import com.example.shop.ordering.domain.Order;

public class ShipOrderInteractor implements ShipOrderInputBoundary {

    private final OrderGateway orders;
    private final InventoryApi inventory;
    private final TransactionRunner transaction;

    public ShipOrderInteractor(
            OrderGateway orders, InventoryApi inventory, TransactionRunner transaction) {
        this.orders = orders;
        this.inventory = inventory;
        this.transaction = transaction;
    }

    @Override
    public OrderOutput ship(ShipOrderInput command) {
        return transaction.call(
                () -> {
                    Order order = Orders.lock(orders, command.orderNumber());
                    order.ship();
                    inventory.deduct(StockRequests.from(order));
                    return OrderOutput.from(orders.save(order));
                });
    }
}
