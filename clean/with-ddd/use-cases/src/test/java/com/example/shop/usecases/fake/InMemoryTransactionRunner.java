package com.example.shop.usecases.fake;

import com.example.shop.usecases.gateway.TransactionRunner;
import java.util.List;
import java.util.function.Supplier;

/** Ném exception ra khỏi transaction thì mọi bảng trở về như lúc bắt đầu, giống database thật. */
public class InMemoryTransactionRunner implements TransactionRunner {

    private final List<InMemoryTable<?>> tables;

    public InMemoryTransactionRunner(InMemoryTable<?>... tables) {
        this.tables = List.of(tables);
    }

    @Override
    public <T> T call(Supplier<T> work) {
        tables.forEach(InMemoryTable::takeSnapshot);
        try {
            return work.get();
        } catch (RuntimeException e) {
            tables.forEach(InMemoryTable::restoreSnapshot);
            throw e;
        }
    }
}
