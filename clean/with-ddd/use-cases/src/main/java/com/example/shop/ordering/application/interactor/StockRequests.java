package com.example.shop.ordering.application.interactor;

import com.example.shop.inventory.api.StockRequest;
import com.example.shop.ordering.domain.Order;
import java.util.List;

/** Dịch các dòng đơn sang ngôn ngữ của Inventory. {@link Order} không biết Inventory tồn tại. */
final class StockRequests {

    private StockRequests() {}

    static List<StockRequest> from(Order order) {
        return order.lines().stream()
                .map(line -> new StockRequest(line.sku(), line.quantity()))
                .toList();
    }
}
