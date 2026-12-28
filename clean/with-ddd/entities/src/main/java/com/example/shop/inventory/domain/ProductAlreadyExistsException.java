package com.example.shop.inventory.domain;

/** SKU không bao giờ được dùng lại, kể cả khi sản phẩm cũ đã ngừng bán. */
public final class ProductAlreadyExistsException extends InventoryException {

    public ProductAlreadyExistsException(String sku) {
        super("SKU " + sku + " đã được dùng.");
    }
}
