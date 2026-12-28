package com.example.shop.inventory.application.view;

import com.example.shop.inventory.domain.Product;

public record ProductView(String sku, String name, long price, boolean discontinued) {

    public static ProductView from(Product product) {
        return new ProductView(
                product.sku().value(),
                product.name(),
                product.price().amount(),
                product.discontinued());
    }
}
