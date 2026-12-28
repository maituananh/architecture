package com.example.shop.ordering.application.service;

import com.example.shop.application.TransactionRunner;
import com.example.shop.ordering.application.port.in.RemoveOrderLineUseCase;
import com.example.shop.ordering.application.port.out.OrderRepository;
import com.example.shop.ordering.application.view.OrderView;
import com.example.shop.ordering.domain.DiscountService;
import com.example.shop.ordering.domain.Order;
import com.example.shop.sharedkernel.Sku;

public class RemoveOrderLineService implements RemoveOrderLineUseCase {

    private final OrderRepository orders;
    private final DiscountService discounts;
    private final TransactionRunner transaction;

    public RemoveOrderLineService(
            OrderRepository orders, DiscountService discounts, TransactionRunner transaction) {
        this.orders = orders;
        this.discounts = discounts;
        this.transaction = transaction;
    }

    @Override
    public OrderView removeLine(RemoveOrderLineCommand command) {
        return transaction.call(
                () -> {
                    Order order = Orders.find(orders, command.orderNumber());
                    order.removeLine(new Sku(command.sku()));
                    discounts.reprice(order);
                    return OrderView.from(orders.save(order));
                });
    }
}
