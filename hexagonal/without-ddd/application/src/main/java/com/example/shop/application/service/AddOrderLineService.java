package com.example.shop.application.service;

import com.example.shop.application.port.in.AddOrderLineUseCase;
import com.example.shop.application.port.out.OrderRepository;
import com.example.shop.application.port.out.ProductRepository;
import com.example.shop.application.port.out.TransactionRunner;
import com.example.shop.application.view.OrderView;
import com.example.shop.domain.Order;

public class AddOrderLineService implements AddOrderLineUseCase {

    private final OrderRepository orders;
    private final ProductRepository products;
    private final TransactionRunner transaction;

    public AddOrderLineService(
            OrderRepository orders, ProductRepository products, TransactionRunner transaction) {
        this.orders = orders;
        this.products = products;
        this.transaction = transaction;
    }

    @Override
    public OrderView addLine(AddOrderLineCommand command) {
        return transaction.call(() -> add(command));
    }

    private OrderView add(AddOrderLineCommand command) {
        Order order = OrderLines.findDraft(orders, command.orderNumber());
        OrderLines.add(order, products, command.sku(), command.quantity());
        OrderTotals.recalculate(order);
        orders.save(order);
        return OrderView.from(order);
    }
}
