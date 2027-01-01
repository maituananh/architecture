package com.example.shop.ordering.application.port.in;

import com.example.shop.ordering.application.view.OrderView;

/**
 * Class mẫu của khái niệm PORT IN (cửa vào).
 *
 * <ul>
 *   <li>Là gì: một interface của lõi, nói rõ bên ngoài được yêu cầu lõi làm việc gì.
 *   <li>Vì sao cần: web, dòng lệnh hay test đều gọi vào cùng một cửa, và không ai thấy bên trong.
 *   <li>N-Layer xử lý ở đâu: không có; controller gọi thẳng class {@code OrderService}.
 *   <li>Đọc thêm: docs/khai-niem/5-hexagonal.md.
 * </ul>
 */
public interface ConfirmOrderUseCase {

    ConfirmOrderResult confirm(ConfirmOrderCommand command);

    /**
     * @param idempotencyKey mã của yêu cầu này. Gửi lại cùng yêu cầu thì gửi cùng mã.
     * @param paymentToken thẻ của khách, dưới dạng mã do cổng thanh toán cấp
     */
    record ConfirmOrderCommand(String orderNumber, String idempotencyKey, String paymentToken) {}

    /**
     * Bị từ chối thanh toán là một KẾT QUẢ, không phải exception. Nếu ném exception, transaction sẽ
     * rollback và ta mất luôn trạng thái PAYMENT_FAILED vừa ghi.
     */
    sealed interface ConfirmOrderResult {

        record Confirmed(OrderView order) implements ConfirmOrderResult {}

        record PaymentDeclined(String orderNumber, String reason) implements ConfirmOrderResult {}
    }
}
