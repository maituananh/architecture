package com.example.shop.usecases.fake;

import com.example.shop.usecases.model.OrderOutput;

/** Ghi lại method nào của output boundary đã được gọi, để test hỏi cho gọn. */
public sealed interface ConfirmOrderResult {

    record Confirmed(OrderOutput order) implements ConfirmOrderResult {}

    record PaymentDeclined(String orderNumber, String reason) implements ConfirmOrderResult {}
}
