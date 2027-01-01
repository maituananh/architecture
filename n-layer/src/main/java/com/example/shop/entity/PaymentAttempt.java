package com.example.shop.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.springframework.data.domain.Persistable;

/**
 * Kết quả của một lần thử thanh toán, lưu theo Idempotency-Key.
 *
 * <p>Nhờ bảng này, client gửi lại cùng yêu cầu (mạng chập chờn, bấm hai lần) sẽ nhận lại kết quả cũ.
 *
 * <p>Class mẫu của IDEMPOTENCY-KEY (chương 3).
 */
@Entity
@Table(name = "payment_attempts")
public class PaymentAttempt implements Persistable<String> {

    @Id private String idempotencyKey;

    private String orderNumber;

    /** Có giá trị khi thu được tiền. */
    private String paymentReference;

    /** Có giá trị khi bị từ chối. */
    private String declineReason;

    /** Dành cho Hibernate. */
    protected PaymentAttempt() {}

    private PaymentAttempt(
            String idempotencyKey,
            String orderNumber,
            String paymentReference,
            String declineReason) {
        this.idempotencyKey = idempotencyKey;
        this.orderNumber = orderNumber;
        this.paymentReference = paymentReference;
        this.declineReason = declineReason;
    }

    public static PaymentAttempt approved(
            String idempotencyKey, String orderNumber, String paymentReference) {
        return new PaymentAttempt(idempotencyKey, orderNumber, paymentReference, null);
    }

    public static PaymentAttempt declined(
            String idempotencyKey, String orderNumber, String declineReason) {
        return new PaymentAttempt(idempotencyKey, orderNumber, null, declineReason);
    }

    @Override
    public String getId() {
        return idempotencyKey;
    }

    /**
     * Luôn là "mới": kết quả chỉ được thêm, không bao giờ được sửa.
     *
     * <p>Không có method này, gặp khoá tự gán, Spring Data sẽ tìm bản ghi cũ và GHI ĐÈ. Khi đó hai đơn
     * gửi cùng một key đúng lúc sẽ cùng được xác nhận bằng một lần thu tiền. Có nó, Spring Data luôn
     * insert, và khoá chính chặn người đến sau.
     */
    @Override
    public boolean isNew() {
        return true;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public boolean isDeclined() {
        return declineReason != null;
    }

    public String getDeclineReason() {
        return declineReason;
    }
}
