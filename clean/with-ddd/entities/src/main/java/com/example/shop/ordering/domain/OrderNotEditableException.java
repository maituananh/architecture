package com.example.shop.ordering.domain;

/** Chỉ đơn nháp mới sửa được dòng. */
public final class OrderNotEditableException extends OrderingException {

    public OrderNotEditableException(String orderNumber) {
        super("Đơn " + orderNumber + " không còn là đơn nháp nên không sửa được.");
    }
}
