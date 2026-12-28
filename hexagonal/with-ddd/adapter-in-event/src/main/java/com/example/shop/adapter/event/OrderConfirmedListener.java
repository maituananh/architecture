package com.example.shop.adapter.event;

import com.example.shop.notification.application.port.in.SendOrderConfirmationUseCase;
import com.example.shop.ordering.api.OrderConfirmedNotice;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Adapter vào: thứ gọi lõi ở đây không phải HTTP mà là một sự kiện trong ứng dụng.
 *
 * <p>AFTER_COMMIT (case D16): chỉ gửi khi đơn đã thật sự được lưu. Transaction rollback thì method này
 * không chạy.
 *
 * <p>Đơn đã lưu xong rồi, nên lỗi gửi email không làm hỏng đơn. Với listener AFTER_COMMIT, Spring cũng tự
 * nuốt exception và chỉ ghi một dòng log chung chung (đã thử với Spring 7.1.1). Vẫn bắt ở đây để log nói
 * rõ đơn nào chưa được báo cho khách.
 *
 * <p>Email được gửi ngay trên thread của request, nên client phải chờ gửi xong mới nhận được phản hồi.
 *
 * <p>Lỗ hổng còn lại: ứng dụng tắt giữa lúc commit và lúc gửi thì email mất luôn. Muốn chắc chắn phải
 * ghi sự kiện vào database trong cùng transaction rồi gửi sau (mẫu Transactional Outbox, ngoài phạm vi
 * dự án).
 */
@Component
class OrderConfirmedListener {

    private static final Logger log = LoggerFactory.getLogger(OrderConfirmedListener.class);

    private final SendOrderConfirmationUseCase sendOrderConfirmation;

    OrderConfirmedListener(SendOrderConfirmationUseCase sendOrderConfirmation) {
        this.sendOrderConfirmation = sendOrderConfirmation;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    void on(OrderConfirmedNotice notice) {
        try {
            sendOrderConfirmation.send(notice);
        } catch (RuntimeException e) {
            log.error("Không gửi được email cho đơn {}", notice.orderNumber(), e);
        }
    }
}
