package com.example.shop.entities.exception;

public final class OrderNotFoundException extends ShopException {

    public OrderNotFoundException(String orderNumber) {
        super("Không có đơn " + orderNumber + ".");
    }
}
