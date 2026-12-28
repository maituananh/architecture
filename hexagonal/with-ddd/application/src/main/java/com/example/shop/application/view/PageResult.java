package com.example.shop.application.view;

import java.util.List;
import java.util.function.Function;

/**
 * Một trang kết quả. Trang đầu tiên là trang 0.
 *
 * <p>Là class của lõi, không phải {@code Page} của Spring Data, vì lõi không biết Spring.
 */
public record PageResult<T>(List<T> items, int page, int size, long totalItems) {

    public int totalPages() {
        return (int) Math.ceilDiv(totalItems, size);
    }

    public <R> PageResult<R> map(Function<T, R> mapper) {
        return new PageResult<>(items.stream().map(mapper).toList(), page, size, totalItems);
    }
}
