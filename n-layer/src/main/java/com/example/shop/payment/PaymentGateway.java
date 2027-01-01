package com.example.shop.payment;

/** Những gì ứng dụng cần ở một cổng thanh toán. */
public interface PaymentGateway {

    ChargeResult charge(String idempotencyKey, long amount, String paymentToken);

    void refund(String paymentReference, long amount);
}
