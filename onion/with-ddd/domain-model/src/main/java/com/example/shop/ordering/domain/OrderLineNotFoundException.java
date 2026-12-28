package com.example.shop.ordering.domain;

public final class OrderLineNotFoundException extends OrderingException {

    public OrderLineNotFoundException(String orderNumber, String sku) {
        super("Đơn " + orderNumber + " không có " + sku + ".");
    }
}
