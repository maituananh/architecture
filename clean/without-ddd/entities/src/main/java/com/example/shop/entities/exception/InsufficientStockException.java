package com.example.shop.entities.exception;

public final class InsufficientStockException extends ShopException {

    public InsufficientStockException(String sku, long needed, long available) {
        super(
                "Sản phẩm %s cần %d nhưng chỉ còn %d.".formatted(sku, needed, available));
    }
}
