package com.example.shop.domain.model.exception;

public final class OrderLineNotFoundException extends ShopException {

    public OrderLineNotFoundException(String orderNumber, String sku) {
        super("Đơn " + orderNumber + " không có " + sku + ".");
    }
}
