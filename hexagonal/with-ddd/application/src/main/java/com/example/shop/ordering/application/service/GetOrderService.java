package com.example.shop.ordering.application.service;

import com.example.shop.application.TransactionRunner;
import com.example.shop.ordering.application.port.in.GetOrderUseCase;
import com.example.shop.ordering.application.port.out.OrderRepository;
import com.example.shop.ordering.application.view.OrderView;

public class GetOrderService implements GetOrderUseCase {

    private final OrderRepository orders;
    private final TransactionRunner transaction;

    public GetOrderService(OrderRepository orders, TransactionRunner transaction) {
        this.orders = orders;
        this.transaction = transaction;
    }

    @Override
    public OrderView getOrder(GetOrderQuery query) {
        return transaction.call(() -> OrderView.from(Orders.find(orders, query.orderNumber())));
    }
}
