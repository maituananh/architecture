package com.example.shop.ordering.application.port.out;

/**
 * Cổng thanh toán hỏng hoặc không trả lời.
 *
 * <p>Khác với "bị từ chối": bị từ chối là một câu trả lời, còn đây là không có câu trả lời nào.
 */
public class PaymentUnavailableException extends RuntimeException {

    public PaymentUnavailableException(String message) {
        super(message);
    }
}
