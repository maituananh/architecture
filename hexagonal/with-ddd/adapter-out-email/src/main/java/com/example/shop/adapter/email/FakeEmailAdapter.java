package com.example.shop.adapter.email;

import com.example.shop.notification.application.port.out.EmailSender;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Máy chủ email giả lập, cắm vào {@link EmailSender}: giữ thư trong bộ nhớ và ghi log. Địa chỉ bắt đầu
 * bằng {@code fail@} thì gửi lỗi, để thử trường hợp máy chủ hỏng.
 */
@Component
public class FakeEmailAdapter implements EmailSender {

    private static final Logger log = LoggerFactory.getLogger(FakeEmailAdapter.class);

    private final List<Email> sent = new CopyOnWriteArrayList<>();

    @Override
    public void send(Email email) {
        if (email.to().startsWith("fail@")) {
            throw new IllegalStateException("Máy chủ email không trả lời.");
        }
        sent.add(email);
        log.info("Gửi email tới {}: {}", email.to(), email.subject());
    }

    /** Các thư đã gửi, để test xem lại. */
    public List<Email> sent() {
        return List.copyOf(sent);
    }
}
