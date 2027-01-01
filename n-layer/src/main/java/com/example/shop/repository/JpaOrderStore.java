package com.example.shop.repository;

import com.example.shop.entity.Order;
import com.example.shop.service.OrderStore;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
class JpaOrderStore implements OrderStore {

    private final OrderJpaRepository orders;

    JpaOrderStore(OrderJpaRepository orders) {
        this.orders = orders;
    }

    @Override
    public Optional<Order> findForUpdate(String orderNumber) {
        return orders.findForUpdate(orderNumber);
    }

    @Override
    public Order save(Order order) {
        return orders.saveAndFlush(order);
    }
}
