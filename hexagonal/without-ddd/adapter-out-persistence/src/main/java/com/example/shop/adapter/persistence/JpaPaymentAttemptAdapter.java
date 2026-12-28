package com.example.shop.adapter.persistence;

import com.example.shop.application.port.out.ConcurrentModificationException;
import com.example.shop.application.port.out.PaymentAttemptRepository;
import com.example.shop.domain.PaymentAttempt;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

@Repository
class JpaPaymentAttemptAdapter implements PaymentAttemptRepository {

    private final PaymentAttemptJpaRepository attempts;

    JpaPaymentAttemptAdapter(PaymentAttemptJpaRepository attempts) {
        this.attempts = attempts;
    }

    @Override
    public Optional<PaymentAttempt> findByKey(String idempotencyKey) {
        return attempts.findById(idempotencyKey)
                .map(
                        entity ->
                                new PaymentAttempt(
                                        entity.idempotencyKey,
                                        entity.orderNumber,
                                        entity.paymentReference,
                                        entity.declineReason));
    }

    @Override
    public void save(PaymentAttempt attempt) {
        PaymentAttemptJpaEntity entity = new PaymentAttemptJpaEntity();
        entity.idempotencyKey = attempt.idempotencyKey();
        entity.orderNumber = attempt.orderNumber();
        entity.paymentReference = attempt.paymentReference();
        entity.declineReason = attempt.declineReason();
        try {
            attempts.saveAndFlush(entity);
        } catch (DataIntegrityViolationException e) {
            throw new ConcurrentModificationException("Idempotency-Key vừa được dùng.", e);
        }
    }
}
