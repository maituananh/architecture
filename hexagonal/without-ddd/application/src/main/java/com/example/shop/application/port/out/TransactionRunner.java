package com.example.shop.application.port.out;

import java.util.function.Supplier;

/**
 * Chạy một việc trong một transaction: xong hết thì lưu, ném exception thì bỏ hết.
 *
 * <p>Lõi quyết định transaction bắt đầu và kết thúc ở đâu, nhưng không biết ai thực hiện. Nhờ vậy lõi
 * không cần {@code @Transactional} của Spring. Đọc thêm: docs/khai-niem/1-nen-tang.md.
 */
public interface TransactionRunner {

    <T> T call(Supplier<T> work);
}
