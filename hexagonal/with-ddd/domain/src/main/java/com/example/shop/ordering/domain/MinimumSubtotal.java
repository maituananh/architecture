package com.example.shop.ordering.domain;

import com.example.shop.sharedkernel.Money;

/** Tổng tiền hàng đạt mức tối thiểu. */
public record MinimumSubtotal(Money minimum) implements OrderSpecification {

    @Override
    public boolean isSatisfiedBy(Order order) {
        return !order.subtotal().isLessThan(minimum);
    }
}
