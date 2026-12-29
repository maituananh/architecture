package com.example.shop.adapter.event;

import com.example.shop.loyalty.application.port.in.UpdateLoyaltyPointsUseCase;
import com.example.shop.ordering.api.OrderCancelledNotice;
import com.example.shop.ordering.api.OrderConfirmedNotice;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Class mẫu của khái niệm EVENTUAL CONSISTENCY: nhất quán sau cùng (case D28).
 *
 * <ul>
 *   <li>Là gì: đơn hàng và điểm thưởng là hai aggregate, sửa trong HAI transaction. Đơn commit trước,
 *       điểm được cộng sau. Có một khoảng ngắn đơn đã xác nhận mà điểm chưa có.
 *   <li>Vì sao cần: điểm hỏng không được làm hỏng việc bán hàng, và đơn không phải chờ khoá của tài
 *       khoản điểm. Ngược lại, tồn kho phải đúng ngay nên vẫn chung transaction với đơn (case D27).
 *   <li>Without-ddd: thường cộng điểm thẳng trong transaction xác nhận; đơn giản hơn, nhưng lỗi cộng
 *       điểm sẽ rollback cả đơn.
 * </ul>
 *
 * <p>Ở đây vẫn chạy trên thread của request nên khoảng trễ rất ngắn. Cái giá thật: cộng điểm lỗi, hoặc
 * ứng dụng tắt ngay sau khi đơn commit, thì điểm mất luôn. Hệ thống thật cần ghi sự kiện vào database rồi
 * thử lại (Transactional Outbox, ngoài phạm vi dự án).
 */
@Component
class LoyaltyPointsListener {

    private static final Logger log = LoggerFactory.getLogger(LoyaltyPointsListener.class);

    private final UpdateLoyaltyPointsUseCase updatePoints;
    private final TransactionTemplate newTransaction;

    LoyaltyPointsListener(
            UpdateLoyaltyPointsUseCase updatePoints, PlatformTransactionManager transactions) {
        this.updatePoints = updatePoints;
        this.newTransaction = new TransactionTemplate(transactions);
        // Bắt buộc. Sau commit, transaction cũ vẫn còn "treo" trên thread; dùng lại nó thì những gì ghi
        // thêm không bao giờ được commit.
        newTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    void on(OrderConfirmedNotice notice) {
        inNewTransaction(notice.orderNumber(), () -> updatePoints.orderConfirmed(notice));
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    void on(OrderCancelledNotice notice) {
        inNewTransaction(notice.orderNumber(), () -> updatePoints.orderCancelled(notice));
    }

    private void inNewTransaction(String orderNumber, Runnable work) {
        try {
            newTransaction.executeWithoutResult(status -> work.run());
        } catch (RuntimeException e) {
            log.error("Không cộng được điểm cho đơn {}", orderNumber, e);
        }
    }
}
