package com.example.shop.usecases.interactor;

import com.example.shop.entities.Order;
import com.example.shop.entities.OrderLine;

/** Tính lại tổng tiền sau khi sửa dòng. */
final class OrderTotals {

    private OrderTotals() {}

    static void recalculate(Order order) {
        long total = 0;
        for (OrderLine line : order.getLines()) {
            total += line.getUnitPrice() * line.getQuantity();
        }
        order.setTotal(total);
    }
}
