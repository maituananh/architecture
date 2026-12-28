package com.example.shop.ordering.application.port.out;

/** Cấp mã đơn mới, không bao giờ trùng kể cả khi nhiều đơn được tạo cùng lúc. */
public interface OrderNumberGenerator {

    String next();
}
