package com.example.shop.ordering.application.interactor;

import com.example.shop.application.TransactionRunner;
import com.example.shop.ordering.application.boundary.GetOrderInputBoundary;
import com.example.shop.ordering.application.boundary.GetOrderOutputBoundary;
import com.example.shop.ordering.application.gateway.OrderGateway;
import com.example.shop.ordering.application.model.OrderOutput;

public class GetOrderInteractor implements GetOrderInputBoundary {

    private final OrderGateway orders;
    private final TransactionRunner transaction;

    public GetOrderInteractor(OrderGateway orders, TransactionRunner transaction) {
        this.orders = orders;
        this.transaction = transaction;
    }

    @Override
    public void getOrder(GetOrderInput input, GetOrderOutputBoundary output) {
        output.present(
                transaction.call(
                        () -> OrderOutput.from(Orders.find(orders, input.orderNumber()))));
    }
}
