package com.example.shop.domain.exception;

public final class ProductNotFoundException extends ShopException {

    public ProductNotFoundException(String sku) {
        super("Không có sản phẩm " + sku + ".");
    }
}
