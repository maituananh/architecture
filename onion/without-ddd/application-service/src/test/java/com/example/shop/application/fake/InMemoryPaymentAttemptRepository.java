package com.example.shop.application.fake;

import com.example.shop.domain.service.PaymentAttemptRepository;
import com.example.shop.domain.model.PaymentAttempt;
import java.util.Optional;

public class InMemoryPaymentAttemptRepository extends InMemoryTable<PaymentAttempt>
        implements PaymentAttemptRepository {

    @Override
    public Optional<PaymentAttempt> findByKey(String idempotencyKey) {
        return Optional.ofNullable(rows.get(idempotencyKey));
    }

    @Override
    public void save(PaymentAttempt attempt) {
        rows.put(attempt.idempotencyKey(), attempt);
    }
}
