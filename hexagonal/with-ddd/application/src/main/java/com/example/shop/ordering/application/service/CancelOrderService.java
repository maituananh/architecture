package com.example.shop.ordering.application.service;

import com.example.shop.inventory.api.InventoryApi;
import com.example.shop.ordering.application.port.in.CancelOrderUseCase;
import com.example.shop.ordering.application.port.out.OrderRepository;
import com.example.shop.ordering.application.port.out.PaymentPort;
import com.example.shop.application.TransactionRunner;
import com.example.shop.ordering.application.view.OrderView;
import com.example.shop.ordering.domain.Order;
import com.example.shop.ordering.domain.OrderStatus;
import com.example.shop.ordering.domain.InvalidOrderStateException;
import com.example.shop.ordering.domain.OrderNotFoundException;

public class CancelOrderService implements CancelOrderUseCase {

    private final OrderRepository orders;
    private final InventoryApi inventory;
    private final PaymentPort payment;
    private final TransactionRunner transaction;

    public CancelOrderService(
            OrderRepository orders,
            InventoryApi inventory,
            PaymentPort payment,
            TransactionRunner transaction) {
        this.orders = orders;
        this.inventory = inventory;
        this.payment = payment;
        this.transaction = transaction;
    }

    @Override
    public OrderView cancel(CancelOrderCommand command) {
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
                            inventory.release(StockRequests.from(order));
                            // Hoàn tiền lỗi thì exception làm rollback cả việc trả hàng.
                            payment.refund(order.getPaymentReference(), order.getTotal());
                        }
                        case SHIPPED, DELIVERED, CANCELLED ->
                                throw new InvalidOrderStateException(
                                        "huỷ", order.getOrderNumber(), order.getStatus());
                    }
                    order.setStatus(OrderStatus.CANCELLED);
                    orders.save(order);
                    return OrderView.from(order);
                });
    }
}
