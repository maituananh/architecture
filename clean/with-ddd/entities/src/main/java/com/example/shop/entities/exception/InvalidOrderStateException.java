package com.example.shop.entities.exception;

import com.example.shop.entities.OrderStatus;

public final class InvalidOrderStateException extends ShopException {

    public InvalidOrderStateException(String action, String orderNumber, OrderStatus status) {
        super(
                "Không thể %s đơn %s khi đơn đang ở trạng thái %s."
                        .formatted(action, orderNumber, status));
    }
}
