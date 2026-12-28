package com.example.shop.domain.exception;

public final class OrderNotFoundException extends ShopException {

    public OrderNotFoundException(String orderNumber) {
        super("Không có đơn " + orderNumber + ".");
    }
}
