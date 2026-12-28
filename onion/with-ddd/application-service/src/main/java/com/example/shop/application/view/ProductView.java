package com.example.shop.application.view;

import com.example.shop.domain.model.Product;

public record ProductView(String sku, String name, long price, boolean discontinued) {

    public static ProductView from(Product product) {
        return new ProductView(
                product.getSku(), product.getName(), product.getPrice(), product.isDiscontinued());
    }
}
