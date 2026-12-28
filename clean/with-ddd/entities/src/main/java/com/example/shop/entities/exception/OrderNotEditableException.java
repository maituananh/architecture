package com.example.shop.entities.exception;

/** Chỉ đơn nháp mới sửa được dòng. */
public final class OrderNotEditableException extends ShopException {

    public OrderNotEditableException(String orderNumber) {
        super("Đơn " + orderNumber + " không còn là đơn nháp nên không sửa được.");
    }
}
