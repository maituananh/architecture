package com.example.shop.adapters.web;

import com.example.shop.adapters.web.dto.OrderResponse;
import com.example.shop.ordering.application.boundary.ConfirmOrderOutputBoundary;
import com.example.shop.ordering.application.model.OrderOutput;

/**
 * Class mẫu của khái niệm PRESENTER.
 *
 * <ul>
 *   <li>Là gì: nhận kết quả của use case và đổi thành thứ để hiển thị.
 *   <li>Vì sao cần: use case không phải biết HTTP. Ở đây "bị từ chối" thành một lỗi 402.
 *   <li>Hexagonal xử lý ở đâu: {@code switch} trên {@code ConfirmOrderResult} ngay trong controller.
 *       Ngắn hơn; Presenter đáng công khi cách hiển thị phức tạp hoặc cần test riêng.
 *   <li>Đọc thêm: docs/khai-niem/4-clean.md.
 * </ul>
 *
 * <p>Giữ kết quả trong field, nên MỖI REQUEST MỘT PRESENTER. Không được biến nó thành bean.
 *
 * <p>Bản không DDD có class cùng tên, làm cùng việc này.
 */
class ConfirmOrderPresenter implements ConfirmOrderOutputBoundary {

    private OrderResponse response;
    private PaymentDeclinedException declined;

    @Override
    public void confirmed(OrderOutput order) {
        response = OrderResponse.from(order);
    }

    @Override
    public void paymentDeclined(String orderNumber, String reason) {
        declined = new PaymentDeclinedException(orderNumber, reason);
    }

    /** Gọi sau khi use case chạy xong. */
    OrderResponse response() {
        if (declined != null) {
            throw declined;
        }
        return response;
    }
}
