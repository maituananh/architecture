package com.example.shop.ordering.application.port.out;

import com.example.shop.sharedkernel.Money;

/**
 * Class mẫu của khái niệm DEPENDENCY INVERSION (đảo chiều phụ thuộc).
 *
 * <ul>
 *   <li>Là gì: bên cần dùng tự định nghĩa interface, bên cung cấp phải làm theo.
 *   <li>Vì sao cần: đổi nhà cung cấp thanh toán thì chỉ viết thêm một adapter, không sửa use case.
 *   <li>N-Layer xử lý ở đâu: {@code OrderService} gọi thẳng class {@code FakePaymentClient}.
 *   <li>Đọc thêm: docs/02-dao-chieu-phu-thuoc.md.
 * </ul>
 */
public interface PaymentPort {

    /**
     * Thu tiền. Gọi lại với cùng key thì nhận lại kết quả cũ, không thu lần hai.
     *
     * @throws PaymentUnavailableException nếu cổng thanh toán hỏng, không biết thu được hay chưa
     */
    ChargeResult charge(String idempotencyKey, Money amount, String paymentToken);

    /**
     * Hoàn tiền.
     *
     * @throws PaymentUnavailableException nếu cổng thanh toán hỏng
     */
    void refund(String paymentReference, Money amount);

    /** Câu trả lời của cổng thanh toán: thu được tiền, hoặc từ chối. */
    sealed interface ChargeResult {

        record Approved(String paymentReference) implements ChargeResult {}

        record Declined(String reason) implements ChargeResult {}
    }
}
