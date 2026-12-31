package com.example.shop.ordering.application.service;

import com.example.shop.ordering.application.port.in.BulkAddOrderLinesUseCase.Line;
import com.example.shop.application.TransactionRunner;
import com.example.shop.inventory.api.InventoryApi;
import com.example.shop.inventory.api.SellableProduct;
import com.example.shop.ordering.application.port.in.BulkAddOrderLinesUseCase;
import com.example.shop.ordering.application.port.out.OrderRepository;
import com.example.shop.ordering.application.view.OrderView;
import com.example.shop.ordering.domain.Order;
import com.example.shop.ordering.domain.ProductSnapshot;
import com.example.shop.sharedkernel.Quantity;
import com.example.shop.sharedkernel.Sku;

public class BulkAddOrderLinesService implements BulkAddOrderLinesUseCase {

    private final OrderRepository orders;
    private final InventoryApi inventory;
    private final TransactionRunner transaction;

    public BulkAddOrderLinesService(
            OrderRepository orders, InventoryApi inventory, TransactionRunner transaction) {
        this.orders = orders;
        this.inventory = inventory;
        this.transaction = transaction;
    }

    @Override
    public OrderView addLines(BulkAddOrderLinesCommand command) {
        return transaction.call(
                () -> {
                    Order order = Orders.find(orders, command.orderNumber());
                    // Đơn không sửa được thì dừng luôn, khỏi hỏi Inventory.
                    order.ensureEditable();
                    for (Line line : command.lines()) {
                        SellableProduct product =
                                inventory.getSellableProduct(new Sku(line.sku()));
                        order.addLine(
                                new ProductSnapshot(
                                        product.sku(), product.name(), product.price()),
                                new Quantity(line.quantity()));
                    }
                    return OrderView.from(orders.save(order));
                });
    }
}
