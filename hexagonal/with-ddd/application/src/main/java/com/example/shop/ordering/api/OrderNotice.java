package com.example.shop.ordering.api;

/** Mọi thông báo Ordering công bố ra ngoài. Sealed để thêm loại mới thì biết ngay ai phải sửa. */
public sealed interface OrderNotice permits OrderConfirmedNotice, OrderCancelledNotice {}
