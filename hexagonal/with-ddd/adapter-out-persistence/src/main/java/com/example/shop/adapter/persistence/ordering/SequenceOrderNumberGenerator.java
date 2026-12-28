package com.example.shop.adapter.persistence.ordering;

import com.example.shop.ordering.application.port.out.OrderNumberGenerator;
import org.springframework.stereotype.Component;

/** Mã đơn lấy từ sequence của PostgreSQL, nên không trùng kể cả khi tạo đồng thời. */
@Component
class SequenceOrderNumberGenerator implements OrderNumberGenerator {

    private final OrderJpaRepository orders;

    SequenceOrderNumberGenerator(OrderJpaRepository orders) {
        this.orders = orders;
    }

    @Override
    public String next() {
        return "ORD-%08d".formatted(orders.nextOrderSequence());
    }
}
