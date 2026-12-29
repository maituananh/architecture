package com.example.shop.fake;

import com.example.shop.ordering.application.port.out.OrderRepository;
import com.example.shop.ordering.domain.Order;
import com.example.shop.ordering.domain.OrderNumber;
import java.util.Optional;

/** Luôn cất và trả bản chép, để use case quên gọi {@code save} thì test thấy ngay. */
class InMemoryOrderRepository extends InMemoryTable<Order> implements OrderRepository {

    @Override
    public Optional<Order> findByNumber(OrderNumber number) {
        return Optional.ofNullable(rows.get(number.value())).map(order -> copy(order, order.version()));
    }

    @Override
    public Optional<Order> findByNumberForUpdate(OrderNumber number) {
        return findByNumber(number);
    }

    @Override
    public Order save(Order order) {
        long nextVersion = order.version() == null ? 0 : order.version() + 1;
        rows.put(order.number().value(), copy(order, nextVersion));
        return copy(order, nextVersion);
    }

    private static Order copy(Order order, Long version) {
        return Order.restore(
                order.number(),
                order.customerEmail(),
                order.shippingAddress(),
                order.createdAt(),
                order.lines(),
                order.promotionCode().orElse(null),
                order.discount(),
                order.status(),
                order.paymentReference(),
                version);
    }
}
