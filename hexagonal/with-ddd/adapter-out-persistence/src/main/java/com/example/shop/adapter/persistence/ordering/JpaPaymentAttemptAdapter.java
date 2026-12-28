package com.example.shop.adapter.persistence.ordering;

import com.example.shop.ordering.domain.OrderNumber;
import com.example.shop.application.ConcurrentModificationException;
import com.example.shop.ordering.application.port.out.PaymentAttemptRepository;
import com.example.shop.ordering.application.PaymentAttempt;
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
