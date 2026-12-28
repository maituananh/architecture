package com.example.shop.entities.exception;

public final class OrderEmptyException extends ShopException {

    public OrderEmptyException(String orderNumber) {
        super("Đơn " + orderNumber + " chưa có sản phẩm nào.");
    }
}
