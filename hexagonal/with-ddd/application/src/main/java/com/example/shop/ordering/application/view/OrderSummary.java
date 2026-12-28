package com.example.shop.ordering.application.view;

import com.example.shop.ordering.domain.OrderStatus;
import java.time.Instant;

/** Một đơn trong danh sách. Chỉ có những gì màn hình danh sách cần. */
public record OrderSummary(
        String orderNumber, OrderStatus status, long total, int lineCount, Instant createdAt) {}
