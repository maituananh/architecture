package com.example.shop.infrastructure.persistence;

import com.example.shop.domain.service.ConcurrentModificationException;
import com.example.shop.domain.service.PaymentAttemptRepository;
import com.example.shop.domain.model.PaymentAttempt;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

@Repository
class JpaPaymentAttemptRepository implements PaymentAttemptRepository {

    private final PaymentAttemptSpringDataRepository attempts;

    JpaPaymentAttemptRepository(PaymentAttemptSpringDataRepository attempts) {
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
