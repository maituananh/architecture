package com.example.shop.adapter.persistence.ordering;

import jakarta.persistence.Embeddable;

/** Lưu thành các cột ngay trong bảng orders. */
@Embeddable
record ShippingAddressJpaEmbeddable(
        String recipientName, String phone, String street, String city) {}
