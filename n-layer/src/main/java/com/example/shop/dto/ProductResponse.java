package com.example.shop.dto;

import com.example.shop.entity.Product;

public record ProductResponse(String sku, String name, long price, boolean discontinued) {

    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getSku(), product.getName(), product.getPrice(), product.isDiscontinued());
    }
}
