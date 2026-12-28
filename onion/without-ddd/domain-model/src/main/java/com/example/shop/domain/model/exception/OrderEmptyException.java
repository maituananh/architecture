package com.example.shop.domain.model.exception;

public final class OrderEmptyException extends ShopException {

    public OrderEmptyException(String orderNumber) {
        super("Đơn " + orderNumber + " chưa có sản phẩm nào.");
    }
}
