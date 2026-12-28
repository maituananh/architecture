package com.example.shop.entities.exception;

/** SKU không bao giờ được dùng lại, kể cả khi sản phẩm cũ đã ngừng bán. */
public final class ProductAlreadyExistsException extends ShopException {

    public ProductAlreadyExistsException(String sku) {
        super("SKU " + sku + " đã được dùng.");
    }
}
