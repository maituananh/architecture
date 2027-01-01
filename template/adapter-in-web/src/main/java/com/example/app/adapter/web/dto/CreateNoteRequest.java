package com.example.app.adapter.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Dữ liệu người gọi gửi lên. Kiểm ở đây để trả lỗi rõ ràng; quy tắc thật vẫn nằm trong model. */
public record CreateNoteRequest(
        @NotBlank @Size(max = 200) String title, @Size(max = 10_000) String body) {}
