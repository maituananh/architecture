package com.example.shop.inventory.application.model;

import com.example.shop.inventory.domain.StockItem;

public record StockOutput(String sku, long onHand, long reserved, long available) {

    public static StockOutput from(StockItem item) {
        return new StockOutput(
                item.sku().value(), item.onHand(), item.reserved(), item.available());
    }
}
