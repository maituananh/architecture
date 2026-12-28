package com.example.shop.sharedkernel;

/** Không thể tạo một Value Object từ giá trị này. */
public class InvalidValueException extends RuntimeException {

    public InvalidValueException(String message) {
        super(message);
    }
}
