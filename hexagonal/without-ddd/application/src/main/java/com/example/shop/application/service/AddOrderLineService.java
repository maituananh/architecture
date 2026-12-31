package com.example.shop.application.service;

import com.example.shop.application.port.in.AddOrderLineUseCase;
import com.example.shop.application.port.out.OrderRepository;
import com.example.shop.application.port.out.ProductRepository;
import com.example.shop.application.port.out.TransactionRunner;
import com.example.shop.application.view.OrderView;
import com.example.shop.domain.Order;
import com.example.shop.domain.OrderLine;
import com.example.shop.domain.OrderStatus;
import com.example.shop.domain.Product;
import com.example.shop.domain.exception.OrderNotEditableException;
import com.example.shop.domain.exception.OrderNotFoundException;
import com.example.shop.domain.exception.ProductDiscontinuedException;
import com.example.shop.domain.exception.ProductNotFoundException;
import com.example.shop.domain.exception.OrderTotalLimitExceededException;
import com.example.shop.domain.exception.QuantityLimitExceededException;
import java.util.Optional;

public class AddOrderLineService implements AddOrderLineUseCase {

    private static final int MAX_QUANTITY_PER_LINE = 10_000;
    private static final long MAX_ORDER_TOTAL = 100_000_000;

    private final OrderRepository orders;
    private final ProductRepository products;
    private final TransactionRunner transaction;

    public AddOrderLineService(
            OrderRepository orders, ProductRepository products, TransactionRunner transaction) {
        this.orders = orders;
        this.products = products;
        this.transaction = transaction;
    }

    @Override
    public OrderView addLine(AddOrderLineCommand command) {
        return transaction.call(() -> add(command));
    }

    private OrderView add(AddOrderLineCommand command) {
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
        return OrderView.from(order);
    }
}
