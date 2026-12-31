package com.example.shop.application.service;

import com.example.shop.application.port.in.BulkAddOrderLinesUseCase;
import com.example.shop.application.port.in.BulkAddOrderLinesUseCase.BulkAddOrderLinesCommand;
import com.example.shop.application.port.in.BulkAddOrderLinesUseCase.Line;
import com.example.shop.application.port.out.OrderRepository;
import com.example.shop.application.port.out.ProductRepository;
import com.example.shop.application.port.out.TransactionRunner;
import com.example.shop.application.view.OrderView;
import com.example.shop.domain.Order;

public class BulkAddOrderLinesService implements BulkAddOrderLinesUseCase {

    private final OrderRepository orders;
    private final ProductRepository products;
    private final TransactionRunner transaction;

    public BulkAddOrderLinesService(
            OrderRepository orders, ProductRepository products, TransactionRunner transaction) {
        this.orders = orders;
        this.products = products;
        this.transaction = transaction;
    }

    @Override
    public OrderView addLines(BulkAddOrderLinesCommand command) {
        return transaction.call(
                () -> {
                    Order order = OrderLines.findDraft(orders, command.orderNumber());
                    for (Line line : command.lines()) {
                        OrderLines.add(order, products, line.sku(), line.quantity());
                    }
                    OrderTotals.recalculate(order);
                    orders.save(order);
                    return OrderView.from(order);
                });
    }
}
