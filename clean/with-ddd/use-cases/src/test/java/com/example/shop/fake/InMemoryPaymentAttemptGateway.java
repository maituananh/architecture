package com.example.shop.fake;

import com.example.shop.ordering.application.PaymentAttempt;
import com.example.shop.ordering.application.gateway.PaymentAttemptGateway;
import java.util.Optional;

class InMemoryPaymentAttemptGateway extends InMemoryTable<PaymentAttempt> implements PaymentAttemptGateway {

    @Override
    public Optional<PaymentAttempt> findByKey(String idempotencyKey) {
        return Optional.ofNullable(rows.get(idempotencyKey));
    }

    @Override
    public void save(PaymentAttempt attempt) {
        rows.put(attempt.idempotencyKey(), attempt);
    }
}
