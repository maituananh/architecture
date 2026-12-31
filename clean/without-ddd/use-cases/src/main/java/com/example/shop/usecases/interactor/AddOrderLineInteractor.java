package com.example.shop.usecases.interactor;

import com.example.shop.usecases.boundary.AddOrderLineInputBoundary;
import com.example.shop.usecases.gateway.OrderGateway;
import com.example.shop.usecases.gateway.ProductGateway;
import com.example.shop.usecases.gateway.TransactionRunner;
import com.example.shop.usecases.model.OrderOutput;
import com.example.shop.entities.Order;
import com.example.shop.entities.OrderLine;
import com.example.shop.entities.OrderStatus;
import com.example.shop.entities.Product;
import com.example.shop.entities.exception.OrderNotEditableException;
import com.example.shop.entities.exception.OrderNotFoundException;
import com.example.shop.entities.exception.ProductDiscontinuedException;
import com.example.shop.entities.exception.ProductNotFoundException;
import com.example.shop.entities.exception.OrderTotalLimitExceededException;
import com.example.shop.entities.exception.QuantityLimitExceededException;
import java.util.Optional;

public class AddOrderLineInteractor implements AddOrderLineInputBoundary {

    private static final int MAX_QUANTITY_PER_LINE = 10_000;
    private static final long MAX_ORDER_TOTAL = 100_000_000;

    private final OrderGateway orders;
    private final ProductGateway products;
    private final TransactionRunner transaction;

    public AddOrderLineInteractor(
            OrderGateway orders, ProductGateway products, TransactionRunner transaction) {
        this.orders = orders;
        this.products = products;
        this.transaction = transaction;
    }

    @Override
    public OrderOutput addLine(AddOrderLineInput command) {
        return transaction.call(() -> add(command));
    }

    private OrderOutput add(AddOrderLineInput command) {
        Order order =
                orders.findByNumber(command.orderNumber())
                        .orElseThrow(() -> new OrderNotFoundException(command.orderNumber()));
        if (order.getStatus() != OrderStatus.DRAFT) {
            throw new OrderNotEditableException(order.getOrderNumber());
        }
        Product product =
                products.findBySku(command.sku())
                        .orElseThrow(() -> new ProductNotFoundException(command.sku()));
        if (product.isDiscontinued()) {
            throw new ProductDiscontinuedException(command.sku());
        }

        Optional<OrderLine> existingLine =
                order.getLines().stream()
                        .filter(line -> line.getSku().equals(command.sku()))
                        .findFirst();
        // Cộng bằng long để số lượng quá lớn không bị tràn thành số âm.
        long newQuantity =
                (long) existingLine.map(OrderLine::getQuantity).orElse(0) + command.quantity();
        if (command.quantity() < 1 || newQuantity > MAX_QUANTITY_PER_LINE) {
            throw new QuantityLimitExceededException(MAX_QUANTITY_PER_LINE);
        }

        if (existingLine.isPresent()) {
            // Chỉ đổi số lượng. Đơn giá vẫn là giá của lần thêm đầu tiên.
            existingLine.get().setQuantity((int) newQuantity);
        } else {
            order.getLines()
                    .add(
                            new OrderLine(
                                    product.getSku(),
                                    product.getName(),
                                    product.getPrice(),
                                    command.quantity()));
        }
        OrderTotals.recalculate(order);
        if (order.getTotal() > MAX_ORDER_TOTAL) {
            throw new OrderTotalLimitExceededException(MAX_ORDER_TOTAL);
        }
        orders.save(order);
        return OrderOutput.from(order);
    }
}
