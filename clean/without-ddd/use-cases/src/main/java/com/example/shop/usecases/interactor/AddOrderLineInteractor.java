package com.example.shop.usecases.interactor;

import com.example.shop.usecases.boundary.AddOrderLineInputBoundary;
import com.example.shop.usecases.gateway.OrderGateway;
import com.example.shop.usecases.gateway.ProductGateway;
import com.example.shop.usecases.gateway.TransactionRunner;
import com.example.shop.usecases.model.OrderOutput;
import com.example.shop.entities.Order;

public class AddOrderLineInteractor implements AddOrderLineInputBoundary {

    private final OrderGateway orders;
    private final ProductGateway products;
    private final TransactionRunner transaction;

    public AddOrderLineInteractor(
            OrderGateway orders, ProductGateway products, TransactionRunner transaction) {
        this.orders = orders;
        this.products = products;
        this.transaction = transaction;
    }

    @Override
    public OrderOutput addLine(AddOrderLineInput command) {
        return transaction.call(() -> add(command));
    }

    private OrderOutput add(AddOrderLineInput command) {
        Order order = OrderLines.findDraft(orders, command.orderNumber());
        OrderLines.add(order, products, command.sku(), command.quantity());
        OrderTotals.recalculate(order);
        orders.save(order);
        return OrderOutput.from(order);
    }
}
