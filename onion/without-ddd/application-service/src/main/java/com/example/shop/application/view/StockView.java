package com.example.shop.application.view;

import com.example.shop.domain.model.Stock;

public record StockView(String sku, long onHand, long reserved, long available) {

    public static StockView from(Stock stock) {
        return new StockView(
                stock.getSku(),
                stock.getOnHand(),
                stock.getReserved(),
                stock.getOnHand() - stock.getReserved());
    }
}
