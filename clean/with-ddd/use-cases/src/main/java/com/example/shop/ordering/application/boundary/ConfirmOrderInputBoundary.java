package com.example.shop.ordering.application.boundary;

/**
 * Class mẫu của khái niệm BOUNDARY, phía đi vào.
 *
 * <ul>
 *   <li>Là gì: interface mà controller gọi để yêu cầu use case làm việc.
 *   <li>Vì sao cần: controller không thấy interactor, chỉ thấy lời hứa này.
 *   <li>Hexagonal xử lý ở đâu: port in {@code ConfirmOrderUseCase}. Khác một chỗ: ở đó method TRẢ VỀ kết
 *       quả; ở đây kết quả đi ra qua {@link ConfirmOrderOutputBoundary}.
 *   <li>Đọc thêm: docs/khai-niem/4-clean.md.
 * </ul>
 *
 * <p>Bản không DDD có class cùng tên, làm cùng việc này.
 */
public interface ConfirmOrderInputBoundary {

    /**
     * @param output nơi nhận kết quả. Mỗi lần gọi một object riêng, nên interactor dùng chung được cho
     *     mọi request.
     */
    void confirm(ConfirmOrderInput input, ConfirmOrderOutputBoundary output);

    /**
     * @param idempotencyKey mã của yêu cầu này. Gửi lại cùng yêu cầu thì gửi cùng mã.
     * @param paymentToken thẻ của khách, dưới dạng mã do cổng thanh toán cấp
     */
    record ConfirmOrderInput(String orderNumber, String idempotencyKey, String paymentToken) {}
}
