package com.example.shop.ordering.application;

import com.example.shop.ordering.domain.OrderNumber;

/**
 * Kết quả của một lần thử thanh toán, lưu theo Idempotency-Key.
 *
 * @param paymentReference có giá trị khi thu được tiền
 * @param declineReason có giá trị khi bị từ chối
 */
public record PaymentAttempt(
        String idempotencyKey,
        OrderNumber orderNumber,
        String paymentReference,
        String declineReason) {

    public static PaymentAttempt approved(
            String idempotencyKey, OrderNumber orderNumber, String paymentReference) {
        return new PaymentAttempt(idempotencyKey, orderNumber, paymentReference, null);
    }

    public static PaymentAttempt declined(
            String idempotencyKey, OrderNumber orderNumber, String declineReason) {
        return new PaymentAttempt(idempotencyKey, orderNumber, null, declineReason);
    }

    public boolean isDeclined() {
        return declineReason != null;
    }
}
