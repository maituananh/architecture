package com.example.shop.infrastructure.persistence;

import com.example.shop.domain.model.PaymentAttempt;
import com.example.shop.domain.service.ConcurrentModificationException;
import com.example.shop.domain.service.PaymentAttemptRepository;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class JdbcPaymentAttemptRepository implements PaymentAttemptRepository {

    private final JdbcClient jdbc;

    JdbcPaymentAttemptRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<PaymentAttempt> findByKey(String idempotencyKey) {
        return jdbc.sql("select * from payment_attempts where idempotency_key = ?")
                .param(idempotencyKey)
                .query(
                        (rs, row) ->
                                new PaymentAttempt(
                                        rs.getString("idempotency_key"),
                                        rs.getString("order_number"),
                                        rs.getString("payment_reference"),
                                        rs.getString("decline_reason")))
                .optional();
    }

    /** Chỉ insert, không bao giờ ghi đè: hai đơn cùng gửi một key thì khoá chính chặn đơn đến sau. */
    @Override
    public void save(PaymentAttempt attempt) {
        try {
            jdbc.sql(
                            """
                            insert into payment_attempts
                                (idempotency_key, order_number, payment_reference, decline_reason)
                            values (?, ?, ?, ?)
                            """)
                    .params(
                            attempt.idempotencyKey(),
                            attempt.orderNumber(),
                            attempt.paymentReference(),
                            attempt.declineReason())
                    .update();
        } catch (DataIntegrityViolationException e) {
            throw new ConcurrentModificationException("Idempotency-Key vừa được dùng.", e);
        }
    }
}
