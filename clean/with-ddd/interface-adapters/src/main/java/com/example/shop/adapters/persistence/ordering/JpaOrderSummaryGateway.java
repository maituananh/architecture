package com.example.shop.adapters.persistence.ordering;

import com.example.shop.application.PageResult;
import com.example.shop.ordering.application.gateway.OrderSummaryGateway;
import com.example.shop.ordering.application.model.OrderSummaryOutput;
import com.example.shop.ordering.domain.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

/** Đường đọc riêng: lấy thẳng các cột cần hiển thị, không dựng Order nào. */
@Component
class JpaOrderSummaryGateway implements OrderSummaryGateway {

    private final OrderJpaRepository orders;

    JpaOrderSummaryGateway(OrderJpaRepository orders) {
        this.orders = orders;
    }

    @Override
    public PageResult<OrderSummaryOutput> find(OrderStatus status, int page, int size) {
        Page<OrderSummaryOutput> found = orders.findSummaries(status, PageRequest.of(page, size));
        return new PageResult<>(found.getContent(), page, size, found.getTotalElements());
    }
}
