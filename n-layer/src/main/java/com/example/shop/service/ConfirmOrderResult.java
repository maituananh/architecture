package com.example.shop.service;

import com.example.shop.dto.OrderResponse;

/**
 * Kết quả xác nhận đơn.
 *
 * <p>Bị từ chối thanh toán là một KẾT QUẢ, không phải exception. Nếu ném exception, transaction sẽ
 * rollback và ta mất luôn trạng thái PAYMENT_FAILED vừa ghi.
 */
public sealed interface ConfirmOrderResult {

    record Confirmed(OrderResponse order) implements ConfirmOrderResult {}

    record PaymentDeclined(String orderNumber, String reason) implements ConfirmOrderResult {}
}
