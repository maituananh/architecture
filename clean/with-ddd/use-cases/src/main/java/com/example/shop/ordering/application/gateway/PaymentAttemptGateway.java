package com.example.shop.ordering.application.gateway;

import com.example.shop.ordering.application.PaymentAttempt;
import java.util.Optional;

public interface PaymentAttemptGateway {

    Optional<PaymentAttempt> findByKey(String idempotencyKey);

    /**
     * Thêm kết quả của một key. Không bao giờ ghi đè kết quả cũ.
     *
     * @throws ConcurrentModificationException nếu key vừa được một yêu cầu khác dùng
     */
    void save(PaymentAttempt attempt);
}
