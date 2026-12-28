package com.example.shop.ordering.domain;

public final class QuantityLimitExceededException extends OrderingException {

    public QuantityLimitExceededException(int maxQuantity) {
        super("Số lượng mỗi sản phẩm trong đơn phải từ 1 đến " + maxQuantity + ".");
    }
}
