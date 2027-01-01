package com.example.shop.repository;

import com.example.shop.entity.PaymentAttempt;
import com.example.shop.service.PaymentAttemptStore;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
class JpaPaymentAttemptStore implements PaymentAttemptStore {

    private final PaymentAttemptJpaRepository attempts;

    JpaPaymentAttemptStore(PaymentAttemptJpaRepository attempts) {
        this.attempts = attempts;
    }

    @Override
    public Optional<PaymentAttempt> findByKey(String idempotencyKey) {
        return attempts.findById(idempotencyKey);
    }

    @Override
    public void add(PaymentAttempt attempt) {
        attempts.save(attempt);
    }
}
