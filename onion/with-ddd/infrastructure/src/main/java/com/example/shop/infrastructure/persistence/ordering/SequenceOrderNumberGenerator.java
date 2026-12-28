package com.example.shop.infrastructure.persistence.ordering;

import com.example.shop.ordering.domain.OrderNumber;
import com.example.shop.ordering.domainservice.OrderNumberGenerator;
import org.springframework.stereotype.Component;

/** Mã đơn lấy từ sequence của PostgreSQL, nên không trùng kể cả khi tạo đồng thời. */
@Component
class SequenceOrderNumberGenerator implements OrderNumberGenerator {

    private final OrderSpringDataRepository orders;

    SequenceOrderNumberGenerator(OrderSpringDataRepository orders) {
        this.orders = orders;
    }

    @Override
    public OrderNumber next() {
        return new OrderNumber("ORD-%08d".formatted(orders.nextOrderSequence()));
    }
}
