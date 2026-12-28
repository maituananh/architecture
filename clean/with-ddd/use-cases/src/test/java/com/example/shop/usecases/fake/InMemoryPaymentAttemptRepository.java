package com.example.shop.usecases.fake;

import com.example.shop.usecases.gateway.PaymentAttemptGateway;
import com.example.shop.entities.PaymentAttempt;
import java.util.Optional;

public class InMemoryPaymentAttemptRepository extends InMemoryTable<PaymentAttempt>
        implements PaymentAttemptGateway {

    @Override
    public Optional<PaymentAttempt> findByKey(String idempotencyKey) {
        return Optional.ofNullable(rows.get(idempotencyKey));
    }

    @Override
    public void save(PaymentAttempt attempt) {
        rows.put(attempt.idempotencyKey(), attempt);
    }
}
