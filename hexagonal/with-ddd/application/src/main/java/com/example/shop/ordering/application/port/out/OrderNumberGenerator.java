package com.example.shop.ordering.application.port.out;

import com.example.shop.ordering.domain.OrderNumber;

/** Cấp mã đơn mới, không bao giờ trùng kể cả khi nhiều đơn được tạo cùng lúc. */
public interface OrderNumberGenerator {

    OrderNumber next();
}
