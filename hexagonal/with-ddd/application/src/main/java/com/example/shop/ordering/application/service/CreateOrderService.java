package com.example.shop.ordering.application.service;

import com.example.shop.application.TransactionRunner;
import com.example.shop.ordering.application.port.in.CreateOrderUseCase;
import com.example.shop.ordering.application.port.out.OrderNumberGenerator;
import com.example.shop.ordering.application.port.out.OrderRepository;
import com.example.shop.ordering.application.view.OrderView;
import com.example.shop.ordering.domain.EmailAddress;
import com.example.shop.ordering.domain.Order;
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
                            Order.createDraft(
                                    orderNumbers.next(),
                                    new EmailAddress(command.customerEmail()),
                                    command.shippingAddress(),
                                    clock.instant());
                    return OrderView.from(orders.save(order));
                });
    }
}
