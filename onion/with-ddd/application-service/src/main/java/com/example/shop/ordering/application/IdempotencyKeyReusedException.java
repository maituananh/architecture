package com.example.shop.ordering.application;

public final class IdempotencyKeyReusedException extends RuntimeException {

    public IdempotencyKeyReusedException() {
        super("Idempotency-Key này đã dùng cho một đơn khác.");
    }
}
