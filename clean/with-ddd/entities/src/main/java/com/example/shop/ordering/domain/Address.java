package com.example.shop.ordering.domain;

import com.example.shop.sharedkernel.InvalidValueException;

/**
 * Địa chỉ giao hàng. Value Object: hai địa chỉ giống hệt nhau là một (case D5).
 *
 * <p>Bản không DDD: {@code ShippingAddress} gồm các chuỗi, chỉ được kiểm ở web.
 */
public record Address(String recipientName, String phone, String street, String city) {

    public Address {
        require(recipientName, "Tên người nhận");
        require(phone, "Số điện thoại");
        require(street, "Địa chỉ");
        require(city, "Thành phố");
    }

    private static void require(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new InvalidValueException(name + " không được để trống.");
        }
    }
}
