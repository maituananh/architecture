package com.example.shop.usecases.model;

import com.example.shop.entities.Product;

public record ProductOutput(String sku, String name, long price, boolean discontinued) {

    public static ProductOutput from(Product product) {
        return new ProductOutput(
                product.getSku(), product.getName(), product.getPrice(), product.isDiscontinued());
    }
}
