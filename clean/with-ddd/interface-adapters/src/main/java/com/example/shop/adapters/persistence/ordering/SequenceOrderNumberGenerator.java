package com.example.shop.adapters.persistence.ordering;

import com.example.shop.ordering.application.gateway.OrderNumberGenerator;
import com.example.shop.ordering.domain.OrderNumber;
import org.springframework.stereotype.Component;

/** Mã đơn lấy từ sequence của PostgreSQL, nên không trùng kể cả khi tạo đồng thời. */
@Component
class SequenceOrderNumberGenerator implements OrderNumberGenerator {

    private final OrderJpaRepository orders;

    SequenceOrderNumberGenerator(OrderJpaRepository orders) {
        this.orders = orders;
    }

    @Override
    public OrderNumber next() {
        return new OrderNumber("ORD-%08d".formatted(orders.nextOrderSequence()));
    }
}
