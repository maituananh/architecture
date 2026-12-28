package com.example.shop.adapter.web;

/**
 * Chỉ dùng trong adapter web, để kết quả "bị từ chối" đi qua cùng đường trả lỗi với mọi lỗi khác.
 *
 * <p>Ném ở đây là an toàn: transaction đã commit trước khi controller nhận được kết quả.
 */
class PaymentDeclinedException extends RuntimeException {

    PaymentDeclinedException(String orderNumber, String reason) {
        super("Đơn " + orderNumber + " chưa thanh toán được: " + reason);
    }
}
