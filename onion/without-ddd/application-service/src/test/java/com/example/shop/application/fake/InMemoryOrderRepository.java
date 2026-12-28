package com.example.shop.application.fake;

import com.example.shop.domain.service.OrderRepository;
import com.example.shop.domain.model.Order;
import com.example.shop.domain.model.OrderLine;
import java.util.List;
import java.util.Optional;

/** Luôn cất và trả bản chép, để use case quên gọi {@code save} thì test thấy ngay. */
public class InMemoryOrderRepository extends InMemoryTable<Order> implements OrderRepository {

    @Override
    public Optional<Order> findByNumber(String orderNumber) {
        return Optional.ofNullable(rows.get(orderNumber)).map(InMemoryOrderRepository::copy);
    }

    @Override
    public Optional<Order> findByNumberForUpdate(String orderNumber) {
        return findByNumber(orderNumber);
    }

    @Override
    public void save(Order order) {
        order.setVersion(order.getVersion() == null ? 0 : order.getVersion() + 1);
        rows.put(order.getOrderNumber(), copy(order));
    }

    private static Order copy(Order order) {
        List<OrderLine> lines =
                order.getLines().stream()
                        .map(
                                line ->
                                        new OrderLine(
                                                line.getSku(),
                                                line.getProductName(),
                                                line.getUnitPrice(),
                                                line.getQuantity()))
                        .toList();
        return new Order(
                order.getOrderNumber(),
                order.getCustomerEmail(),
                order.getShippingAddress(),
                order.getCreatedAt(),
                lines,
                order.getStatus(),
                order.getTotal(),
                order.getPaymentReference(),
                order.getVersion());
    }
}
