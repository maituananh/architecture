package com.example.shop.error;

/** Mã lỗi trả về cho client. Client dựa vào mã này, không dựa vào câu chữ trong thông báo. */
public enum ErrorCode {
    VALIDATION_FAILED,

    ORDER_NOT_FOUND,
    ORDER_LINE_NOT_FOUND,
    PRODUCT_NOT_FOUND,

    ORDER_EMPTY,
    ORDER_NOT_EDITABLE,
    INVALID_ORDER_STATE,
    QUANTITY_LIMIT_EXCEEDED,
    PRODUCT_ALREADY_EXISTS,
    PRODUCT_DISCONTINUED,
    INSUFFICIENT_STOCK,
    IDEMPOTENCY_KEY_REUSED,
    CONCURRENT_MODIFICATION,

    PAYMENT_DECLINED,
    PAYMENT_UNAVAILABLE,

    INTERNAL_ERROR
}
