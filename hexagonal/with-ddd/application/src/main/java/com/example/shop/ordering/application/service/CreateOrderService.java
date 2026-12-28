package com.example.shop.ordering.application.service;

import com.example.shop.application.TransactionRunner;
import com.example.shop.ordering.application.port.in.CreateOrderUseCase;
import com.example.shop.ordering.application.port.out.OrderNumberGenerator;
import com.example.shop.ordering.application.port.out.OrderRepository;
import com.example.shop.ordering.application.view.OrderView;
import com.example.shop.ordering.domain.DiscountService;
import com.example.shop.ordering.domain.EmailAddress;
import com.example.shop.ordering.domain.Order;
import com.example.shop.ordering.domain.PromotionCode;
import java.time.Clock;

public class CreateOrderService implements CreateOrderUseCase {

    private final OrderRepository orders;
    private final OrderNumberGenerator orderNumbers;
    private final DiscountService discounts;
    private final TransactionRunner transaction;
    private final Clock clock;

    public CreateOrderService(
            OrderRepository orders,
            OrderNumberGenerator orderNumbers,
            DiscountService discounts,
            TransactionRunner transaction,
            Clock clock) {
        this.orders = orders;
        this.orderNumbers = orderNumbers;
        this.discounts = discounts;
        this.transaction = transaction;
        this.clock = clock;
    }

    @Override
    public OrderView createOrder(CreateOrderCommand command) {
        // Kiểm tra mã trước khi lấy số đơn, để mã sai không làm phí một số.
        PromotionCode promotionCode = knownCode(command.promotionCode());
        return transaction.call(
                () -> {
                    Order order =
                            Order.createDraft(
                                    orderNumbers.next(),
                                    new EmailAddress(command.customerEmail()),
                                    command.shippingAddress(),
                                    clock.instant(),
                                    promotionCode);
                    return OrderView.from(orders.save(order));
                });
    }

    private PromotionCode knownCode(String value) {
        if (value == null) {
            return null;
        }
        PromotionCode code = new PromotionCode(value);
        discounts.requireKnown(code);
        return code;
    }
}
