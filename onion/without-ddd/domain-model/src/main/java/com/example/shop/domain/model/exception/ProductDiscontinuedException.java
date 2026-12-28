package com.example.shop.domain.model.exception;

public final class ProductDiscontinuedException extends ShopException {

    public ProductDiscontinuedException(String sku) {
        super("Sản phẩm " + sku + " đã ngừng bán.");
    }
}
