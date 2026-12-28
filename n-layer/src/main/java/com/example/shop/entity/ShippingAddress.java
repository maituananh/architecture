package com.example.shop.entity;

import jakarta.persistence.Embeddable;

/** Lưu thành các cột ngay trong bảng orders, không có bảng riêng. */
@Embeddable
public record ShippingAddress(String recipientName, String phone, String street, String city) {}
