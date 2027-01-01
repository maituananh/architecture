package com.example.shop.service;

import com.example.shop.entity.PaymentAttempt;
import java.util.Optional;

/** Sổ ghi kết quả của từng Idempotency-Key. */
public interface PaymentAttemptStore {

    Optional<PaymentAttempt> findByKey(String idempotencyKey);

    /** Thêm mới. Key đã có thì phải báo lỗi, không được ghi đè. */
    void add(PaymentAttempt attempt);
}
