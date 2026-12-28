package com.example.shop.adapters.persistence.ordering;

import com.example.shop.application.ConcurrentModificationException;
import com.example.shop.ordering.application.PaymentAttempt;
import com.example.shop.ordering.application.gateway.PaymentAttemptGateway;
import com.example.shop.ordering.domain.OrderNumber;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

@Repository
class JpaPaymentAttemptGateway implements PaymentAttemptGateway {

    private final PaymentAttemptJpaRepository attempts;

    JpaPaymentAttemptGateway(PaymentAttemptJpaRepository attempts) {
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
