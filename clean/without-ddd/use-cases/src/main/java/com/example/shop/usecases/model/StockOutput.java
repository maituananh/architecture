package com.example.shop.usecases.model;

import com.example.shop.entities.Stock;

public record StockOutput(String sku, long onHand, long reserved, long available) {

    public static StockOutput from(Stock stock) {
        return new StockOutput(
                stock.getSku(),
                stock.getOnHand(),
                stock.getReserved(),
                stock.getOnHand() - stock.getReserved());
    }
}
