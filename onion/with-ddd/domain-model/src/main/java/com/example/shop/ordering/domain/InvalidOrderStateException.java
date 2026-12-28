package com.example.shop.ordering.domain;

import com.example.shop.ordering.domain.OrderStatus;

public final class InvalidOrderStateException extends OrderingException {

    public InvalidOrderStateException(String action, String orderNumber, OrderStatus status) {
        super(
                "Không thể %s đơn %s khi đơn đang ở trạng thái %s."
                        .formatted(action, orderNumber, status));
    }
}
