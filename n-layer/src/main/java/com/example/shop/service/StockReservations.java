package com.example.shop.service;

import java.util.Map;

/** Giữ và trả hàng trong kho. */
public interface StockReservations {

    /** Giữ hàng cho cả đơn, hoặc không giữ gì nếu có một sản phẩm không đủ. */
    void reserve(Map<String, Long> quantityBySku);

    void release(Map<String, Long> quantityBySku);
}
