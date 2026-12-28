package com.example.shop.application.service;

import com.example.shop.application.port.in.CreateOrderUseCase;
import com.example.shop.application.port.out.OrderNumberGenerator;
import com.example.shop.application.port.out.OrderRepository;
import com.example.shop.application.port.out.TransactionRunner;
import com.example.shop.application.view.OrderView;
import com.example.shop.domain.Order;
import java.time.Clock;

public class CreateOrderService implements CreateOrderUseCase {

    private final OrderRepository orders;
    private final OrderNumberGenerator orderNumbers;
    private final TransactionRunner transaction;
    private final Clock clock;

    public CreateOrderService(
            OrderRepository orders,
            OrderNumberGenerator orderNumbers,
            TransactionRunner transaction,
            Clock clock) {
        this.orders = orders;
        this.orderNumbers = orderNumbers;
        this.transaction = transaction;
        this.clock = clock;
    }

    @Override
    public OrderView createOrder(CreateOrderCommand command) {
        return transaction.call(
                () -> {
                    Order order =
                            new Order(
                                    orderNumbers.next(),
                                    command.customerEmail(),
                                    command.shippingAddress(),
                                    clock.instant());
                    orders.save(order);
                    return OrderView.from(order);
                });
    }
}
