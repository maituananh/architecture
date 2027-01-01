package com.example.shop.bootstrap;

import com.example.shop.usecases.gateway.ConcurrentModificationException;
import com.example.shop.usecases.gateway.TransactionRunner;
import java.util.function.Supplier;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Hiện thực {@link TransactionRunner} bằng Spring.
 *
 * <p>Làm cùng việc với {@code @Transactional}: ném exception ra ngoài thì rollback. Khác ở chỗ lõi gọi
 * nó qua interface của chính mình, nên lõi không dính Spring.
 *
 * <p>Class mẫu của TRANSACTION, ROLLBACK (chương 6).
 */
@Component
class SpringTransactionRunner implements TransactionRunner {

    private final TransactionTemplate transaction;

    SpringTransactionRunner(TransactionTemplate transaction) {
        this.transaction = transaction;
    }

    @Override
    public <T> T call(Supplier<T> work) {
        try {
            return transaction.execute(status -> work.get());
        } catch (ConcurrencyFailureException | DataIntegrityViolationException e) {
            // Lỗi chỉ lộ ra lúc commit thì gateway không kịp đổi, nên đổi ở đây.
            throw new ConcurrentModificationException("Dữ liệu vừa bị người khác thay đổi.", e);
        }
    }
}
