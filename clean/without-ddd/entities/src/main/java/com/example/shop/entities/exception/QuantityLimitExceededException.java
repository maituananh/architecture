package com.example.shop.entities.exception;

public final class QuantityLimitExceededException extends ShopException {

    public QuantityLimitExceededException(int maxQuantity) {
        super("Số lượng mỗi sản phẩm trong đơn phải từ 1 đến " + maxQuantity + ".");
    }
}
