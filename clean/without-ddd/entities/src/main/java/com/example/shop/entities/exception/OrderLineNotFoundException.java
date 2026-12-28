package com.example.shop.entities.exception;

public final class OrderLineNotFoundException extends ShopException {

    public OrderLineNotFoundException(String orderNumber, String sku) {
        super("Đơn " + orderNumber + " không có " + sku + ".");
    }
}
