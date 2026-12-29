package com.example.shop.usecases.gateway;

/**
 * Class mẫu của khái niệm DEPENDENCY INVERSION (đảo chiều phụ thuộc).
 *
 * <ul>
 *   <li>Là gì: bên cần dùng tự định nghĩa interface, bên cung cấp phải làm theo.
 *   <li>Vì sao cần: đổi nhà cung cấp thanh toán thì chỉ viết thêm một class ở vòng ngoài.
 *   <li>Hexagonal xử lý ở đâu: {@code PaymentPort}, cùng các method.
 *   <li>Đọc thêm: docs/khai-niem/4-clean.md.
 * </ul>
 */
public interface PaymentGateway {

    /**
     * Thu tiền. Gọi lại với cùng key thì nhận lại kết quả cũ, không thu lần hai.
     *
     * @throws PaymentUnavailableException nếu cổng thanh toán hỏng, không biết thu được hay chưa
     */
    ChargeResult charge(String idempotencyKey, long amount, String paymentToken);

    /**
     * Hoàn tiền.
     *
     * @throws PaymentUnavailableException nếu cổng thanh toán hỏng
     */
    void refund(String paymentReference, long amount);

    /** Câu trả lời của cổng thanh toán: thu được tiền, hoặc từ chối. */
    sealed interface ChargeResult {

        record Approved(String paymentReference) implements ChargeResult {}

        record Declined(String reason) implements ChargeResult {}
    }
}
