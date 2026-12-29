package com.example.shop.fake;

import com.example.shop.ordering.application.PaymentAttempt;
import com.example.shop.ordering.application.port.out.PaymentAttemptRepository;
import java.util.Optional;

class InMemoryPaymentAttemptRepository extends InMemoryTable<PaymentAttempt> implements PaymentAttemptRepository {

    @Override
    public Optional<PaymentAttempt> findByKey(String idempotencyKey) {
        return Optional.ofNullable(rows.get(idempotencyKey));
    }

    @Override
    public void save(PaymentAttempt attempt) {
        rows.put(attempt.idempotencyKey(), attempt);
    }
}
