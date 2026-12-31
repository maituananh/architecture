package com.example.shop.usecases.interactor;

import com.example.shop.entities.Order;
import com.example.shop.usecases.boundary.BulkAddOrderLinesInputBoundary;
import com.example.shop.usecases.boundary.BulkAddOrderLinesInputBoundary.BulkAddOrderLinesInput;
import com.example.shop.usecases.boundary.BulkAddOrderLinesInputBoundary.Line;
import com.example.shop.usecases.gateway.OrderGateway;
import com.example.shop.usecases.gateway.ProductGateway;
import com.example.shop.usecases.gateway.TransactionRunner;
import com.example.shop.usecases.model.OrderOutput;

public class BulkAddOrderLinesInteractor implements BulkAddOrderLinesInputBoundary {

    private final OrderGateway orders;
    private final ProductGateway products;
    private final TransactionRunner transaction;

    public BulkAddOrderLinesInteractor(
            OrderGateway orders, ProductGateway products, TransactionRunner transaction) {
        this.orders = orders;
        this.products = products;
        this.transaction = transaction;
    }

    @Override
    public OrderOutput addLines(BulkAddOrderLinesInput command) {
        return transaction.call(
                () -> {
                    Order order = OrderLines.findDraft(orders, command.orderNumber());
                    for (Line line : command.lines()) {
                        OrderLines.add(order, products, line.sku(), line.quantity());
                    }
                    OrderTotals.recalculate(order);
                    orders.save(order);
                    return OrderOutput.from(order);
                });
    }
}
