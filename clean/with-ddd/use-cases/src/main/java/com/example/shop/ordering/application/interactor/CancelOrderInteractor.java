package com.example.shop.ordering.application.interactor;

import com.example.shop.application.TransactionRunner;
import com.example.shop.inventory.api.InventoryApi;
import com.example.shop.ordering.application.boundary.CancelOrderInputBoundary;
import com.example.shop.ordering.application.gateway.OrderGateway;
import com.example.shop.ordering.application.gateway.PaymentGateway;
import com.example.shop.ordering.application.model.OrderOutput;
import com.example.shop.ordering.domain.Order;

public class CancelOrderInteractor implements CancelOrderInputBoundary {

    private final OrderGateway orders;
    private final InventoryApi inventory;
    private final PaymentGateway payment;
    private final TransactionRunner transaction;

    public CancelOrderInteractor(
            OrderGateway orders,
            InventoryApi inventory,
            PaymentGateway payment,
            TransactionRunner transaction) {
        this.orders = orders;
        this.inventory = inventory;
        this.payment = payment;
        this.transaction = transaction;
    }

    @Override
    public OrderOutput cancel(CancelOrderInput command) {
        return transaction.call(
                () -> {
                    Order order = Orders.lock(orders, command.orderNumber());
                    // Hoàn tiền lỗi thì exception làm rollback, đơn vẫn CONFIRMED (R14).
                    if (order.isPaidAndNotShipped()) {
                        inventory.release(StockRequests.from(order));
                        payment.refund(order.paymentReference(), order.total());
                    }
                    order.cancel();
                    return OrderOutput.from(orders.save(order));
                });
    }
}
