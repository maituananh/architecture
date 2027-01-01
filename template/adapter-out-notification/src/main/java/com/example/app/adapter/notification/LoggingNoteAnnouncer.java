package com.example.app.adapter.notification;

import com.example.app.application.port.out.NoteAnnouncer;
import com.example.app.domain.Note;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Bản mẫu chỉ ghi log. Thay bằng email, tin nhắn hay lời gọi hệ thống khác ở đây, lõi không đổi.
 *
 * <p>Tin được gửi sau khi commit và chỉ nằm trong bộ nhớ: ứng dụng tắt đúng lúc đó thì tin mất. Không
 * được phép mất thì cần Outbox.
 */
@Component
class LoggingNoteAnnouncer implements NoteAnnouncer {

    private static final Logger log = LoggerFactory.getLogger(LoggingNoteAnnouncer.class);

    @Override
    public void created(Note note) {
        log.info("Đã tạo ghi chú {}", note.id());
    }
}
