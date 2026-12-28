package com.example.shop.usecases.interactor;

import com.example.shop.entities.exception.OrderNotFoundException;
import com.example.shop.usecases.boundary.GetOrderInputBoundary;
import com.example.shop.usecases.boundary.GetOrderOutputBoundary;
import com.example.shop.usecases.gateway.OrderGateway;
import com.example.shop.usecases.gateway.TransactionRunner;
import com.example.shop.usecases.model.OrderOutput;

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
                        () ->
                                orders.findByNumber(input.orderNumber())
                                        .map(OrderOutput::from)
                                        .orElseThrow(
                                                () ->
                                                        new OrderNotFoundException(
                                                                input.orderNumber()))));
    }
}
