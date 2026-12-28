package com.example.shop.domain.exception;

public final class IdempotencyKeyReusedException extends ShopException {

    public IdempotencyKeyReusedException() {
        super("Idempotency-Key này đã dùng cho một đơn khác.");
    }
}
