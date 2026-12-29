package com.example.shop.loyalty.domain;

import com.example.shop.sharedkernel.InvalidValueException;

/** Khách trong mắt context Loyalty. Context này tự đặt kiểu của mình, không mượn của Ordering. */
public record CustomerId(String value) {

    public CustomerId {
        if (value == null || value.isBlank()) {
            throw new InvalidValueException("Thiếu mã khách hàng.");
        }
    }
}
