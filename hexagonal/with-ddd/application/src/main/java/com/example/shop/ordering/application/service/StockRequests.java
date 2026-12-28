package com.example.shop.ordering.application.service;

import com.example.shop.inventory.api.StockRequest;
import com.example.shop.ordering.domain.Order;
import com.example.shop.sharedkernel.Quantity;
import com.example.shop.sharedkernel.Sku;
import java.util.List;

/** Dịch các dòng đơn sang ngôn ngữ của Inventory. Order không biết Inventory tồn tại. */
final class StockRequests {

    private StockRequests() {}

    static List<StockRequest> from(Order order) {
        return order.getLines().stream()
                .map(line -> new StockRequest(new Sku(line.getSku()), new Quantity(line.getQuantity())))
                .toList();
    }
}
