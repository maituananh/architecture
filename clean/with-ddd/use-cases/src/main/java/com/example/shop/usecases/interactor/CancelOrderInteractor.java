package com.example.shop.usecases.interactor;

import com.example.shop.usecases.boundary.CancelOrderInputBoundary;
import com.example.shop.usecases.gateway.OrderGateway;
import com.example.shop.usecases.gateway.PaymentGateway;
import com.example.shop.usecases.gateway.TransactionRunner;
import com.example.shop.usecases.model.OrderOutput;
import com.example.shop.entities.Order;
import com.example.shop.entities.OrderStatus;
import com.example.shop.entities.exception.InvalidOrderStateException;
import com.example.shop.entities.exception.OrderNotFoundException;

public class CancelOrderInteractor implements CancelOrderInputBoundary {

    private final OrderGateway orders;
    private final StockOperations stock;
    private final PaymentGateway payment;
    private final TransactionRunner transaction;

    public CancelOrderInteractor(
            OrderGateway orders,
            StockOperations stock,
            PaymentGateway payment,
            TransactionRunner transaction) {
        this.orders = orders;
        this.stock = stock;
        this.payment = payment;
        this.transaction = transaction;
    }

    @Override
    public OrderOutput cancel(CancelOrderInput command) {
        return transaction.call(
                () -> {
                    Order order =
                            orders.findByNumberForUpdate(command.orderNumber())
                                    .orElseThrow(
                                            () ->
                                                    new OrderNotFoundException(
                                                            command.orderNumber()));
                    switch (order.getStatus()) {
                        case DRAFT, PAYMENT_FAILED -> {
                            // Chưa giữ hàng, chưa thu tiền, nên không có gì phải trả lại.
                        }
                        case CONFIRMED -> {
                            stock.release(order);
                            // Hoàn tiền lỗi thì exception làm rollback cả việc trả hàng.
                            payment.refund(order.getPaymentReference(), order.getTotal());
                        }
                        case SHIPPED, DELIVERED, CANCELLED ->
                                throw new InvalidOrderStateException(
                                        "huỷ", order.getOrderNumber(), order.getStatus());
                    }
                    order.setStatus(OrderStatus.CANCELLED);
                    orders.save(order);
                    return OrderOutput.from(order);
                });
    }
}
