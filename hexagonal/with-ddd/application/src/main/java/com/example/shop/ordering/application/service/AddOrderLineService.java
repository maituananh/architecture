package com.example.shop.ordering.application.service;

import com.example.shop.application.TransactionRunner;
import com.example.shop.inventory.api.InventoryApi;
import com.example.shop.inventory.api.SellableProduct;
import com.example.shop.ordering.application.port.in.AddOrderLineUseCase;
import com.example.shop.ordering.application.port.out.OrderRepository;
import com.example.shop.ordering.application.view.OrderView;
import com.example.shop.ordering.domain.DiscountService;
import com.example.shop.ordering.domain.Order;
import com.example.shop.ordering.domain.ProductSnapshot;
import com.example.shop.sharedkernel.Quantity;
import com.example.shop.sharedkernel.Sku;

/**
 * Thêm sản phẩm vào đơn nháp.
 *
 * <p>Use case chỉ điều phối, luật của đơn nằm trong {@code Order} (chương 23).
 *
 * <p>Bản không DDD: service cùng tên tự kiểm trạng thái, số lượng, và tự tính lại tổng.
 */
public class AddOrderLineService implements AddOrderLineUseCase {

    private final OrderRepository orders;
    private final InventoryApi inventory;
    private final DiscountService discounts;
    private final TransactionRunner transaction;

    public AddOrderLineService(
            OrderRepository orders,
            InventoryApi inventory,
            DiscountService discounts,
            TransactionRunner transaction) {
        this.orders = orders;
        this.inventory = inventory;
        this.discounts = discounts;
        this.transaction = transaction;
    }

    @Override
    public OrderView addLine(AddOrderLineCommand command) {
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
                    discounts.reprice(order);
                    return OrderView.from(orders.save(order));
                });
    }
}
