package com.example.app.application.port.out;

import java.util.function.Supplier;

/**
 * Chạy một việc trong một transaction: xong hết thì lưu, ném exception thì bỏ hết.
 *
 * <p>Lõi quyết định transaction bắt đầu và kết thúc ở đâu, nhưng không biết ai thực hiện. Nhờ vậy lõi
 * không cần {@code @Transactional} của Spring.
 */
public interface TransactionRunner {

    <T> T call(Supplier<T> work);
}
