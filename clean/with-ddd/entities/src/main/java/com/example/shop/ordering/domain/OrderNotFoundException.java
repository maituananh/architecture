package com.example.shop.ordering.domain;

public final class OrderNotFoundException extends OrderingException {

    public OrderNotFoundException(String orderNumber) {
        super("Không có đơn " + orderNumber + ".");
    }
}
