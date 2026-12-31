package com.example.shop.repository;

import com.example.shop.entity.PaymentAttempt;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class PaymentAttemptRepository {

    private final JdbcClient jdbc;

    public PaymentAttemptRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<PaymentAttempt> findById(String idempotencyKey) {
        return jdbc.sql("select * from payment_attempts where idempotency_key = ?")
                .param(idempotencyKey)
                .query(
                        (rs, row) -> {
                            String key = rs.getString("idempotency_key");
                            String order = rs.getString("order_number");
                            String reason = rs.getString("decline_reason");
                            return reason == null
                                    ? PaymentAttempt.approved(
                                            key, order, rs.getString("payment_reference"))
                                    : PaymentAttempt.declined(key, order, reason);
                        })
                .optional();
    }

    /** Chỉ insert, không bao giờ ghi đè: hai đơn cùng gửi một key thì khoá chính chặn đơn đến sau. */
    public void save(PaymentAttempt attempt) {
        jdbc.sql(
                        """
                        insert into payment_attempts
                            (idempotency_key, order_number, payment_reference, decline_reason)
                        values (?, ?, ?, ?)
                        """)
                .params(
                        attempt.getIdempotencyKey(),
                        attempt.getOrderNumber(),
                        attempt.getPaymentReference(),
                        attempt.getDeclineReason())
                .update();
    }
}
