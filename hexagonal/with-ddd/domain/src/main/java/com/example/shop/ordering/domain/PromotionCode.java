package com.example.shop.ordering.domain;

import com.example.shop.sharedkernel.InvalidValueException;

/** Mã khuyến mãi khách nhập. */
public record PromotionCode(String value) {

    public PromotionCode {
        if (value == null || value.isBlank()) {
            throw new InvalidValueException("Mã khuyến mãi không được để trống.");
        }
    }
}
