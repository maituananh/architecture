package com.example.shop.ordering.domain;

public final class OrderEmptyException extends OrderingException {

    public OrderEmptyException(String orderNumber) {
        super("Đơn " + orderNumber + " chưa có sản phẩm nào.");
    }
}
