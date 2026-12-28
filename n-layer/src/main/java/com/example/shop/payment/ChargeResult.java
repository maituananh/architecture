package com.example.shop.payment;

/** Câu trả lời của cổng thanh toán: thu được tiền, hoặc từ chối. */
public sealed interface ChargeResult {

    record Approved(String paymentReference) implements ChargeResult {}

    record Declined(String reason) implements ChargeResult {}
}
