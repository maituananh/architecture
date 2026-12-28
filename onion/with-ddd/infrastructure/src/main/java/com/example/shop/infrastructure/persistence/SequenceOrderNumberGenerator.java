package com.example.shop.infrastructure.persistence;

import com.example.shop.domain.service.OrderNumberGenerator;
import org.springframework.stereotype.Component;

/** Mã đơn lấy từ sequence của PostgreSQL, nên không trùng kể cả khi tạo đồng thời. */
@Component
class SequenceOrderNumberGenerator implements OrderNumberGenerator {

    private final OrderSpringDataRepository orders;

    SequenceOrderNumberGenerator(OrderSpringDataRepository orders) {
        this.orders = orders;
    }

    @Override
    public String next() {
        return "ORD-%08d".formatted(orders.nextOrderSequence());
    }
}
