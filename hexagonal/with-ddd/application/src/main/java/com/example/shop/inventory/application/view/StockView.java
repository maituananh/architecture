package com.example.shop.inventory.application.view;

import com.example.shop.inventory.domain.StockItem;

public record StockView(String sku, long onHand, long reserved, long available) {

    public static StockView from(StockItem item) {
        return new StockView(
                item.sku().value(), item.onHand(), item.reserved(), item.available());
    }
}
