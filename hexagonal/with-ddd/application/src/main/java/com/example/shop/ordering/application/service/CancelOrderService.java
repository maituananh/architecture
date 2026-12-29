package com.example.shop.ordering.application.service;

import com.example.shop.application.TransactionRunner;
import com.example.shop.inventory.api.InventoryApi;
import com.example.shop.ordering.application.port.in.CancelOrderUseCase;
import com.example.shop.ordering.application.port.out.OrderNoticePublisher;
import com.example.shop.ordering.application.port.out.OrderRepository;
import com.example.shop.ordering.application.port.out.PaymentPort;
import com.example.shop.ordering.application.view.OrderView;
import com.example.shop.ordering.domain.Order;

public class CancelOrderService implements CancelOrderUseCase {

    private final OrderRepository orders;
    private final InventoryApi inventory;
    private final PaymentPort payment;
    private final OrderNoticePublisher notices;
    private final TransactionRunner transaction;

    public CancelOrderService(
            OrderRepository orders,
            InventoryApi inventory,
            PaymentPort payment,
            OrderNoticePublisher notices,
            TransactionRunner transaction) {
        this.orders = orders;
        this.inventory = inventory;
        this.payment = payment;
        this.notices = notices;
        this.transaction = transaction;
    }

    @Override
    public OrderView cancel(CancelOrderCommand command) {
        return transaction.call(
                () -> {
                    Order order = Orders.lock(orders, command.orderNumber());
                    // Hoàn tiền lỗi thì exception làm rollback, đơn vẫn CONFIRMED (R14).
                    if (order.isPaidAndNotShipped()) {
                        inventory.release(StockRequests.from(order));
                        payment.refund(order.paymentReference(), order.total());
                    }
                    order.cancel();
                    Order saved = orders.save(order);
                    OrderNotices.publishEventsOf(order, notices);
                    return OrderView.from(saved);
                });
    }
}
