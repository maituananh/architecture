package com.example.shop.error;

/**
 * Một quy tắc nghiệp vụ không cho phép làm việc này.
 *
 * <p>Service chỉ nói sai ở đâu. Đổi sang HTTP status nào là việc của GlobalExceptionHandler.
 */
public class BusinessException extends RuntimeException {

    private final ErrorCode code;

    public BusinessException(ErrorCode code, String message) {
        super(message);
        this.code = code;
    }

    public ErrorCode getCode() {
        return code;
    }
}
