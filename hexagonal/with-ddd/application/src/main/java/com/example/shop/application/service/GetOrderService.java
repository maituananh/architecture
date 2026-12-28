package com.example.shop.application.service;

import com.example.shop.application.port.in.GetOrderUseCase;
import com.example.shop.application.port.out.OrderRepository;
import com.example.shop.application.port.out.TransactionRunner;
import com.example.shop.application.view.OrderView;
import com.example.shop.domain.exception.OrderNotFoundException;

public class GetOrderService implements GetOrderUseCase {

    private final OrderRepository orders;
    private final TransactionRunner transaction;

    public GetOrderService(OrderRepository orders, TransactionRunner transaction) {
        this.orders = orders;
        this.transaction = transaction;
    }

    @Override
    public OrderView getOrder(GetOrderQuery query) {
        return transaction.call(
                () ->
                        orders.findByNumber(query.orderNumber())
                                .map(OrderView::from)
                                .orElseThrow(
                                        () -> new OrderNotFoundException(query.orderNumber())));
    }
}
