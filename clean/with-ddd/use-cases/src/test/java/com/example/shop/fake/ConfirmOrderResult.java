package com.example.shop.fake;

import com.example.shop.ordering.application.model.OrderOutput;

/** Kết quả mà output boundary nhận được, gói lại để test hỏi cho gọn. */
public sealed interface ConfirmOrderResult {

    record Confirmed(OrderOutput order) implements ConfirmOrderResult {}

    record PaymentDeclined(String orderNumber, String reason) implements ConfirmOrderResult {}
}
