package com.example.shop.adapter.web;

import org.springframework.http.HttpStatus;

/**
 * Mã lỗi trả về cho client, mỗi mã kèm HTTP status.
 *
 * <p>Chỉ adapter web biết tới bảng này. Lõi chỉ ném exception có tên.
 */
enum ErrorCode {
    VALIDATION_FAILED(HttpStatus.BAD_REQUEST),

    ORDER_NOT_FOUND(HttpStatus.NOT_FOUND),
    ORDER_LINE_NOT_FOUND(HttpStatus.NOT_FOUND),
    PRODUCT_NOT_FOUND(HttpStatus.NOT_FOUND),

    ORDER_EMPTY(HttpStatus.CONFLICT),
    ORDER_NOT_EDITABLE(HttpStatus.CONFLICT),
    INVALID_ORDER_STATE(HttpStatus.CONFLICT),
    QUANTITY_LIMIT_EXCEEDED(HttpStatus.CONFLICT),
    ORDER_TOTAL_LIMIT_EXCEEDED(HttpStatus.CONFLICT),
    PRODUCT_ALREADY_EXISTS(HttpStatus.CONFLICT),
    PRODUCT_DISCONTINUED(HttpStatus.CONFLICT),
    INSUFFICIENT_STOCK(HttpStatus.CONFLICT),
    IDEMPOTENCY_KEY_REUSED(HttpStatus.CONFLICT),
    CONCURRENT_MODIFICATION(HttpStatus.CONFLICT),

    PAYMENT_DECLINED(HttpStatus.PAYMENT_REQUIRED),
    PAYMENT_UNAVAILABLE(HttpStatus.BAD_GATEWAY),

    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR);

    private final HttpStatus status;

    ErrorCode(HttpStatus status) {
        this.status = status;
    }

    HttpStatus status() {
        return status;
    }
}
