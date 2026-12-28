package com.example.shop.domain.model.exception;

public final class IdempotencyKeyReusedException extends ShopException {

    public IdempotencyKeyReusedException() {
        super("Idempotency-Key này đã dùng cho một đơn khác.");
    }
}
