package com.example.shop.ordering.domain;

import com.example.shop.sharedkernel.InvalidValueException;

/** Định danh của một đơn hàng (case D6). */
public record OrderNumber(String value) {

    public OrderNumber {
        if (value == null || value.isBlank()) {
            throw new InvalidValueException("Mã đơn không được để trống.");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
