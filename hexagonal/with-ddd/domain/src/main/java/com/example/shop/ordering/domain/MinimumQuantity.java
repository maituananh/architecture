package com.example.shop.ordering.domain;

import com.example.shop.sharedkernel.Quantity;

/** Có ít nhất một mặt hàng được mua từ số lượng này trở lên. */
public record MinimumQuantity(Quantity minimum) implements OrderSpecification {

    @Override
    public boolean isSatisfiedBy(Order order) {
        return order.lines().stream().anyMatch(line -> line.quantity().value() >= minimum.value());
    }
}
