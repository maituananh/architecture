package com.example.shop.ordering.application.service;

import com.example.shop.inventory.api.InventoryApi;
import com.example.shop.inventory.api.SellableProduct;
import com.example.shop.sharedkernel.Sku;
import com.example.shop.ordering.application.port.in.AddOrderLineUseCase;
import com.example.shop.ordering.application.port.out.OrderRepository;
import com.example.shop.application.TransactionRunner;
import com.example.shop.ordering.application.view.OrderView;
import com.example.shop.ordering.domain.Order;
import com.example.shop.ordering.domain.OrderLine;
import com.example.shop.ordering.domain.OrderStatus;
import com.example.shop.ordering.domain.OrderNotEditableException;
import com.example.shop.ordering.domain.OrderNotFoundException;
import com.example.shop.ordering.domain.QuantityLimitExceededException;
import java.util.Optional;

public class AddOrderLineService implements AddOrderLineUseCase {

    private static final int MAX_QUANTITY_PER_LINE = 10_000;

    private final OrderRepository orders;
    private final InventoryApi inventory;
    private final TransactionRunner transaction;

    public AddOrderLineService(
            OrderRepository orders, InventoryApi inventory, TransactionRunner transaction) {
        this.orders = orders;
        this.inventory = inventory;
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
        SellableProduct product = inventory.getSellableProduct(new Sku(command.sku()));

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
                                    product.sku().value(),
                                    product.name(),
                                    product.price().amount(),
                                    command.quantity()));
        }
        OrderTotals.recalculate(order);
        orders.save(order);
        return OrderView.from(order);
    }
}
