package com.example.shop.dto;

import com.example.shop.entity.Stock;

public record StockResponse(String sku, long onHand, long reserved, long available) {

    public static StockResponse from(Stock stock) {
        return new StockResponse(
                stock.getSku(),
                stock.getOnHand(),
                stock.getReserved(),
                stock.getOnHand() - stock.getReserved());
    }
}
