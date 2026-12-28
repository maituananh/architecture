package com.example.shop.adapter.web.dto;

import com.example.shop.application.view.PageResult;
import java.util.List;

/**
 * Một trang kết quả dưới dạng JSON.
 *
 * <p>Cần class riêng vì {@code totalPages} của {@link PageResult} là method, không phải thành phần của
 * record, nên sẽ không tự xuất hiện trong JSON.
 */
public record PageResponse<T>(List<T> items, int page, int size, long totalItems, int totalPages) {

    public static <T> PageResponse<T> from(PageResult<T> result) {
        return new PageResponse<>(
                result.items(),
                result.page(),
                result.size(),
                result.totalItems(),
                result.totalPages());
    }
}
