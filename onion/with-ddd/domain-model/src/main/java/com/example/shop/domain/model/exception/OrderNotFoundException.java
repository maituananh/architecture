package com.example.shop.domain.model.exception;

public final class OrderNotFoundException extends ShopException {

    public OrderNotFoundException(String orderNumber) {
        super("Không có đơn " + orderNumber + ".");
    }
}
