package com.example.shop.ordering.domain;

import com.example.shop.sharedkernel.InvalidValueException;

/** Địa chỉ email của khách. Định dạng chi tiết do web kiểm tra; ở đây giữ điều tối thiểu. */
public record EmailAddress(String value) {

    public EmailAddress {
        if (value == null || !value.contains("@")) {
            throw new InvalidValueException("Email không hợp lệ.");
        }
    }
}
