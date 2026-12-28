package com.example.shop.entities.exception;

public final class IdempotencyKeyReusedException extends ShopException {

    public IdempotencyKeyReusedException() {
        super("Idempotency-Key này đã dùng cho một đơn khác.");
    }
}
