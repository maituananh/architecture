package com.example.shop.ordering.application.boundary;

import com.example.shop.ordering.application.model.OrderOutput;

/**
 * Class mẫu của khái niệm BOUNDARY, phía đi ra.
 *
 * <ul>
 *   <li>Là gì: interface do use case định nghĩa, presenter ở vòng ngoài hiện thực.
 *   <li>Vì sao cần: use case đẩy kết quả ra ngoài mà không phụ thuộc vào ai hiển thị nó.
 *   <li>Hexagonal xử lý ở đâu: {@code sealed interface ConfirmOrderResult}. Ở đây mỗi kết quả là một
 *       method.
 *   <li>Đọc thêm: docs/khai-niem/4-clean.md.
 * </ul>
 *
 * <p>Interactor gọi đúng một trong hai method, đúng một lần.
 *
 * <p>Bản không DDD có class cùng tên, làm cùng việc này.
 */
public interface ConfirmOrderOutputBoundary {

    void confirmed(OrderOutput order);

    /**
     * Bị từ chối là một KẾT QUẢ, không phải exception. Ném exception thì transaction rollback và mất
     * trạng thái PAYMENT_FAILED vừa ghi.
     */
    void paymentDeclined(String orderNumber, String reason);
}
