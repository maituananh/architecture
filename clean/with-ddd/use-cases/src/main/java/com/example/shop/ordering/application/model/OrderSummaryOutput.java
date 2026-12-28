package com.example.shop.ordering.application.model;

import com.example.shop.ordering.domain.OrderStatus;
import java.time.Instant;

/** Một đơn trong danh sách. Chỉ có những gì màn hình danh sách cần. */
public record OrderSummaryOutput(
        String orderNumber, OrderStatus status, long total, int lineCount, Instant createdAt) {}
