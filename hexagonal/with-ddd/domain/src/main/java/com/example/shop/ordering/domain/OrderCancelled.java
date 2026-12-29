package com.example.shop.ordering.domain;

/** Đơn đã bị huỷ. Domain Event, cùng loại với {@link OrderConfirmed}. */
public record OrderCancelled(OrderNumber orderNumber, EmailAddress customerEmail)
        implements OrderEvent {}
