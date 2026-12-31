package com.example.shop.application.service;

import com.example.shop.application.port.out.OrderRepository;
import com.example.shop.application.port.out.ProductRepository;
import com.example.shop.domain.Order;
import com.example.shop.domain.OrderLine;
import com.example.shop.domain.OrderStatus;
import com.example.shop.domain.Product;
import com.example.shop.domain.exception.OrderNotEditableException;
import com.example.shop.domain.exception.OrderNotFoundException;
import com.example.shop.domain.exception.ProductDiscontinuedException;
import com.example.shop.domain.exception.ProductNotFoundException;
import com.example.shop.domain.exception.QuantityLimitExceededException;
import java.util.Optional;

/** Luật của việc thêm dòng (R3, R4, R5), dùng chung cho thêm một dòng và thêm nhiều dòng. */
final class OrderLines {

    private static final int MAX_QUANTITY_PER_LINE = 10_000;

    private OrderLines() {}

    static Order findDraft(OrderRepository orders, String orderNumber) {
        Order order =
                orders.findByNumber(orderNumber)
                        .orElseThrow(() -> new OrderNotFoundException(orderNumber));
        if (order.getStatus() != OrderStatus.DRAFT) {
            throw new OrderNotEditableException(order.getOrderNumber());
        }
        return order;
    }

    static void add(Order order, ProductRepository products, String sku, int quantity) {
        Product product =
                products.findBySku(sku)
                        .orElseThrow(() -> new ProductNotFoundException(sku));
        if (product.isDiscontinued()) {
            throw new ProductDiscontinuedException(sku);
        }

        Optional<OrderLine> existingLine =
                order.getLines().stream()
                        .filter(line -> line.getSku().equals(sku))
                        .findFirst();
        // Cộng bằng long để số lượng quá lớn không bị tràn thành số âm.
        long newQuantity =
                (long) existingLine.map(OrderLine::getQuantity).orElse(0) + quantity;
        if (quantity < 1 || newQuantity > MAX_QUANTITY_PER_LINE) {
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
                                    quantity));
        }
    }
}
