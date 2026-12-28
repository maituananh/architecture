package com.example.shop.adapter.persistence.ordering;

import com.example.shop.ordering.application.port.out.OrderSummaryQuery;
import com.example.shop.ordering.application.view.OrderSummary;
import com.example.shop.application.PageResult;
import com.example.shop.ordering.domain.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

/** Đường đọc riêng: lấy thẳng các cột cần hiển thị, không dựng Order nào. */
@Component
class JpaOrderSummaryQuery implements OrderSummaryQuery {

    private final OrderJpaRepository orders;

    JpaOrderSummaryQuery(OrderJpaRepository orders) {
        this.orders = orders;
    }

    @Override
    public PageResult<OrderSummary> find(OrderStatus status, int page, int size) {
        Page<OrderSummary> found = orders.findSummaries(status, PageRequest.of(page, size));
        return new PageResult<>(found.getContent(), page, size, found.getTotalElements());
    }
}
