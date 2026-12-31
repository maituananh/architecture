package com.example.shop.entity;


/** Lưu thành các cột ngay trong bảng orders, không có bảng riêng. */
public record ShippingAddress(String recipientName, String phone, String street, String city) {}
