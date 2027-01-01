package com.example.app.domain;

import java.time.Instant;
import java.util.UUID;

/**
 * Một ghi chú. Đây là phần MẪU: đổi tên hoặc xoá khi bạn có model của mình.
 *
 * <p>Quy tắc nằm ngay ở đây: không tạo được một ghi chú không có tiêu đề, dù gọi từ web, từ dòng lệnh
 * hay từ test.
 */
public record Note(UUID id, String title, String body, Instant createdAt) {

    public static final int MAX_TITLE_LENGTH = 200;

    public Note {
        if (title == null || title.isBlank()) {
            throw new InvalidNoteException("Ghi chú phải có tiêu đề.");
        }
        if (title.length() > MAX_TITLE_LENGTH) {
            throw new InvalidNoteException("Tiêu đề dài tối đa " + MAX_TITLE_LENGTH + " ký tự.");
        }
        if (body == null) {
            body = "";
        }
    }
}
