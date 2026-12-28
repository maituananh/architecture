package com.example.shop.infrastructure.persistence.ordering;

import com.example.shop.ordering.domain.OrderNumber;
import com.example.shop.domainservice.ConcurrentModificationException;
import com.example.shop.ordering.application.PaymentAttemptRepository;
import com.example.shop.ordering.application.PaymentAttempt;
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
                                        new OrderNumber(entity.orderNumber),
                                        entity.paymentReference,
                                        entity.declineReason));
    }

    @Override
    public void save(PaymentAttempt attempt) {
        PaymentAttemptJpaEntity entity = new PaymentAttemptJpaEntity();
        entity.idempotencyKey = attempt.idempotencyKey();
        entity.orderNumber = attempt.orderNumber().value();
        entity.paymentReference = attempt.paymentReference();
        entity.declineReason = attempt.declineReason();
        try {
            attempts.saveAndFlush(entity);
        } catch (DataIntegrityViolationException e) {
            throw new ConcurrentModificationException("Idempotency-Key vừa được dùng.", e);
        }
    }
}
