package com.example.shop.inventory.application.model;

import com.example.shop.inventory.domain.Product;

public record ProductOutput(String sku, String name, long price, boolean discontinued) {

    public static ProductOutput from(Product product) {
        return new ProductOutput(
                product.sku().value(),
                product.name(),
                product.price().amount(),
                product.discontinued());
    }
}
