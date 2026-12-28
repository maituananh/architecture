package com.example.shop.dto;

import com.example.shop.entity.OrderStatus;
import java.time.Instant;

/** Một đơn trong danh sách. Chỉ có những gì màn hình danh sách cần. */
public record OrderSummaryResponse(
        String orderNumber, OrderStatus status, long total, int lineCount, Instant createdAt) {}
