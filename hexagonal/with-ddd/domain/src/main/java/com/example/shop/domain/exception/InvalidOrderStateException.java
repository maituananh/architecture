package com.example.shop.domain.exception;

import com.example.shop.domain.OrderStatus;

public final class InvalidOrderStateException extends ShopException {

    public InvalidOrderStateException(String action, String orderNumber, OrderStatus status) {
        super(
                "Không thể %s đơn %s khi đơn đang ở trạng thái %s."
                        .formatted(action, orderNumber, status));
    }
}
