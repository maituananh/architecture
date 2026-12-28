package com.example.shop.inventory.domain;

public final class InsufficientStockException extends InventoryException {

    public InsufficientStockException(String sku, long needed, long available) {
        super(
                "Sản phẩm %s cần %d nhưng chỉ còn %d.".formatted(sku, needed, available));
    }
}
