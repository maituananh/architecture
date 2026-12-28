package com.example.shop.inventory.domain;

public final class ProductNotFoundException extends InventoryException {

    public ProductNotFoundException(String sku) {
        super("Không có sản phẩm " + sku + ".");
    }
}
