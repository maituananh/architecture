package com.example.shop.usecases.model;

import com.example.shop.entities.OrderStatus;
import java.time.Instant;

/** Một đơn trong danh sách. Chỉ có những gì màn hình danh sách cần. */
public record OrderSummaryOutput(
        String orderNumber, OrderStatus status, long total, int lineCount, Instant createdAt) {}
