package com.example.shop.ordering.api;

/** Thông báo "đơn đã huỷ": bản công khai của Domain Event {@code OrderCancelled}. */
public record OrderCancelledNotice(String orderNumber, String customerEmail)
        implements OrderNotice {}
