package com.example.shop.infrastructure.persistence.ordering;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.springframework.data.domain.Persistable;

@Entity
@Table(schema = "ordering", name = "payment_attempts")
class PaymentAttemptJpaEntity implements Persistable<String> {

    @Id String idempotencyKey;

    String orderNumber;

    String paymentReference;

    String declineReason;

    PaymentAttemptJpaEntity() {}

    @Override
    public String getId() {
        return idempotencyKey;
    }

    /**
     * Luôn là "mới": kết quả chỉ được thêm, không bao giờ được sửa.
     *
     * <p>Không có method này, gặp khoá tự gán, Spring Data sẽ tìm bản ghi cũ và GHI ĐÈ. Khi đó hai đơn
     * gửi cùng một key đúng lúc sẽ cùng được xác nhận bằng một lần thu tiền.
     */
    @Override
    public boolean isNew() {
        return true;
    }
}
