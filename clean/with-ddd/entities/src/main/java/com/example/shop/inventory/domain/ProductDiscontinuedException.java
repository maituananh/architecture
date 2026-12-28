package com.example.shop.inventory.domain;

public final class ProductDiscontinuedException extends InventoryException {

    public ProductDiscontinuedException(String sku) {
        super("Sản phẩm " + sku + " đã ngừng bán.");
    }
}
