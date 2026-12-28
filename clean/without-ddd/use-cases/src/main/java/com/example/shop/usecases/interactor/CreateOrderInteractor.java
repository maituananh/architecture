package com.example.shop.usecases.interactor;

import com.example.shop.usecases.boundary.CreateOrderInputBoundary;
import com.example.shop.usecases.gateway.OrderNumberGenerator;
import com.example.shop.usecases.gateway.OrderGateway;
import com.example.shop.usecases.gateway.TransactionRunner;
import com.example.shop.usecases.model.OrderOutput;
import com.example.shop.entities.Order;
import java.time.Clock;

public class CreateOrderInteractor implements CreateOrderInputBoundary {

    private final OrderGateway orders;
    private final OrderNumberGenerator orderNumbers;
    private final TransactionRunner transaction;
    private final Clock clock;

    public CreateOrderInteractor(
            OrderGateway orders,
            OrderNumberGenerator orderNumbers,
            TransactionRunner transaction,
            Clock clock) {
        this.orders = orders;
        this.orderNumbers = orderNumbers;
        this.transaction = transaction;
        this.clock = clock;
    }

    @Override
    public OrderOutput createOrder(CreateOrderInput command) {
        return transaction.call(
                () -> {
                    Order order =
                            new Order(
                                    orderNumbers.next(),
                                    command.customerEmail(),
                                    command.shippingAddress(),
                                    clock.instant());
                    orders.save(order);
                    return OrderOutput.from(order);
                });
    }
}
