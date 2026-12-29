package com.example.shop.ordering.domain;

/** Những việc đã xảy ra với đơn mà nơi khác có thể quan tâm. Sealed để không nơi nào xử lý sót. */
public sealed interface OrderEvent permits OrderConfirmed, OrderCancelled {}
