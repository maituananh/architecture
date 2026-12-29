package com.example.shop.loyalty.domain;

import com.example.shop.sharedkernel.InvalidValueException;

/** Mã của đơn đã sinh ra điểm. Loyalty chỉ cần nhớ mã, không cần biết gì khác về đơn. */
public record OrderReference(String value) {

    public OrderReference {
        if (value == null || value.isBlank()) {
            throw new InvalidValueException("Thiếu mã đơn hàng.");
        }
    }
}
