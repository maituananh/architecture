package com.example.shop.ordering.application.interactor;

import com.example.shop.ordering.application.boundary.BulkAddOrderLinesInputBoundary.Line;
import com.example.shop.application.TransactionRunner;
import com.example.shop.inventory.api.InventoryApi;
import com.example.shop.inventory.api.SellableProduct;
import com.example.shop.ordering.application.boundary.BulkAddOrderLinesInputBoundary;
import com.example.shop.ordering.application.gateway.OrderGateway;
import com.example.shop.ordering.application.model.OrderOutput;
import com.example.shop.ordering.domain.Order;
import com.example.shop.ordering.domain.ProductSnapshot;
import com.example.shop.sharedkernel.Quantity;
import com.example.shop.sharedkernel.Sku;

public class BulkAddOrderLinesInteractor implements BulkAddOrderLinesInputBoundary {

    private final OrderGateway orders;
    private final InventoryApi inventory;
    private final TransactionRunner transaction;

    public BulkAddOrderLinesInteractor(
            OrderGateway orders, InventoryApi inventory, TransactionRunner transaction) {
        this.orders = orders;
        this.inventory = inventory;
        this.transaction = transaction;
    }

    @Override
    public OrderOutput addLines(BulkAddOrderLinesInput command) {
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
                    return OrderOutput.from(orders.save(order));
                });
    }
}
