package com.example.shop.application.port.out;

/**
 * Dữ liệu đã bị người khác thay đổi kể từ lúc ta đọc.
 *
 * <p>Đây là class của lõi, không phải class trùng tên trong {@code java.util}.
 */
public class ConcurrentModificationException extends RuntimeException {

    public ConcurrentModificationException(String message, Throwable cause) {
        super(message, cause);
    }
}
