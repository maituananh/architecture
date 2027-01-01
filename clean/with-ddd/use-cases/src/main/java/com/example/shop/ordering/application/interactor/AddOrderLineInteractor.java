package com.example.shop.ordering.application.interactor;

import com.example.shop.application.TransactionRunner;
import com.example.shop.inventory.api.InventoryApi;
import com.example.shop.inventory.api.SellableProduct;
import com.example.shop.ordering.application.boundary.AddOrderLineInputBoundary;
import com.example.shop.ordering.application.gateway.OrderGateway;
import com.example.shop.ordering.application.model.OrderOutput;
import com.example.shop.ordering.domain.Order;
import com.example.shop.ordering.domain.ProductSnapshot;
import com.example.shop.sharedkernel.Quantity;
import com.example.shop.sharedkernel.Sku;

/**
 * Thêm sản phẩm vào đơn nháp.
 *
 * <p>Use case chỉ điều phối, luật của đơn nằm trong {@code Order} (chương 23).
 *
 * <p>Bản không DDD: class cùng tên tự kiểm trạng thái, số lượng, và tự tính lại tổng.
 */
public class AddOrderLineInteractor implements AddOrderLineInputBoundary {

    private final OrderGateway orders;
    private final InventoryApi inventory;
    private final TransactionRunner transaction;

    public AddOrderLineInteractor(
            OrderGateway orders, InventoryApi inventory, TransactionRunner transaction) {
        this.orders = orders;
        this.inventory = inventory;
        this.transaction = transaction;
    }

    @Override
    public OrderOutput addLine(AddOrderLineInput command) {
        return transaction.call(
                () -> {
                    Order order = Orders.find(orders, command.orderNumber());
                    // Đơn không sửa được thì dừng luôn, khỏi hỏi Inventory.
                    order.ensureEditable();
                    SellableProduct product =
                            inventory.getSellableProduct(new Sku(command.sku()));
                    order.addLine(
                            new ProductSnapshot(product.sku(), product.name(), product.price()),
                            new Quantity(command.quantity()));
                    return OrderOutput.from(orders.save(order));
                });
    }
}
