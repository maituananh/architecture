package com.example.app.bootstrap;

import com.example.app.application.port.out.TransactionRunner;
import java.util.function.Supplier;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Hiện thực {@link TransactionRunner} bằng Spring: giống {@code @Transactional}, nhưng lõi gọi qua
 * interface của chính nó nên không dính Spring.
 */
@Component
class SpringTransactionRunner implements TransactionRunner {

    private final TransactionTemplate transaction;

    SpringTransactionRunner(TransactionTemplate transaction) {
        this.transaction = transaction;
    }

    @Override
    public <T> T call(Supplier<T> work) {
        return transaction.execute(status -> work.get());
    }
}
