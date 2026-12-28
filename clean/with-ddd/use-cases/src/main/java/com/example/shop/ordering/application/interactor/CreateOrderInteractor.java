package com.example.shop.ordering.application.interactor;

import com.example.shop.application.TransactionRunner;
import com.example.shop.ordering.application.boundary.CreateOrderInputBoundary;
import com.example.shop.ordering.application.gateway.OrderGateway;
import com.example.shop.ordering.application.gateway.OrderNumberGenerator;
import com.example.shop.ordering.application.model.OrderOutput;
import com.example.shop.ordering.domain.EmailAddress;
import com.example.shop.ordering.domain.Order;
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
                            Order.createDraft(
                                    orderNumbers.next(),
                                    new EmailAddress(command.customerEmail()),
                                    command.shippingAddress(),
                                    clock.instant());
                    return OrderOutput.from(orders.save(order));
                });
    }
}
