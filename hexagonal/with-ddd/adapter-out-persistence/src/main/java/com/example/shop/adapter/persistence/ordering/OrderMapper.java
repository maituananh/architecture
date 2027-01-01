package com.example.shop.adapter.persistence.ordering;

import com.example.shop.ordering.domain.Address;
import com.example.shop.ordering.domain.EmailAddress;
import com.example.shop.ordering.domain.Order;
import com.example.shop.ordering.domain.OrderLine;
import com.example.shop.ordering.domain.OrderNumber;
import com.example.shop.ordering.domain.PromotionCode;
import com.example.shop.sharedkernel.Money;
import com.example.shop.sharedkernel.Quantity;
import com.example.shop.sharedkernel.Sku;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Đổi qua lại giữa aggregate {@link Order} và {@link OrderJpaEntity}.
 *
 * <p>Class mẫu của khái niệm PERSISTENCE IGNORANCE (case D11): domain không biết mình được lưu thế nào.
 * Cái giá là phải viết mapper này.
 *
 * <p>Bản không DDD cũng có mapper. Khác ở chỗ bên này đơn phải được dựng lại qua {@code Order.restore()}.
 */
final class OrderMapper {

    private OrderMapper() {}

    static Order toDomain(OrderJpaEntity entity) {
        ShippingAddressJpaEmbeddable address = entity.shippingAddress;
        List<OrderLine> lines =
                entity.lines.stream()
                        .map(
                                line ->
                                        new OrderLine(
                                                new Sku(line.sku),
                                                line.productName,
                                                new Money(line.unitPrice),
                                                new Quantity(line.quantity)))
                        .toList();
        return Order.restore(
                new OrderNumber(entity.orderNumber),
                new EmailAddress(entity.customerEmail),
                new Address(
                        address.recipientName(), address.phone(), address.street(), address.city()),
                entity.createdAt,
                lines,
                entity.promotionCode == null ? null : new PromotionCode(entity.promotionCode),
                new Money(entity.discount),
                entity.status,
                entity.paymentReference,
                entity.version);
    }

    /**
     * Chép mọi thứ của đơn sang entity. Các dòng được ghép theo SKU.
     *
     * @return true nếu có dòng được thêm, xoá hoặc đổi số lượng
     */
    static boolean copy(Order order, OrderJpaEntity entity) {
        Address address = order.shippingAddress();
        entity.orderNumber = order.number().value();
        entity.status = order.status();
        entity.customerEmail = order.customerEmail().value();
        entity.shippingAddress =
                new ShippingAddressJpaEmbeddable(
                        address.recipientName(), address.phone(), address.street(), address.city());
        entity.promotionCode = order.promotionCode().map(PromotionCode::value).orElse(null);
        entity.discount = order.discount().amount();
        // Cột total chỉ để đường đọc danh sách dùng. Domain luôn tự tính lại.
        entity.total = order.total().amount();
        entity.paymentReference = order.paymentReference();
        entity.createdAt = order.createdAt();
        return copyLines(order, entity);
    }

    /**
     * Sửa danh sách dòng tại chỗ thay vì xoá hết rồi thêm lại: dòng còn thì cập nhật, dòng mất thì xoá,
     * dòng mới thì thêm. Nhờ vậy Hibernate chỉ ghi đúng những gì đã đổi.
     */
    private static boolean copyLines(Order order, OrderJpaEntity entity) {
        Map<String, OrderLine> wanted = new HashMap<>();
        order.lines().forEach(line -> wanted.put(line.sku().value(), line));

        boolean changed = entity.lines.removeIf(existing -> !wanted.containsKey(existing.sku));
        for (OrderLineJpaEntity existing : entity.lines) {
            int quantity = Math.toIntExact(wanted.remove(existing.sku).quantity().value());
            changed |= existing.quantity != quantity;
            existing.quantity = quantity;
        }
        for (OrderLine line : order.lines()) {
            if (wanted.containsKey(line.sku().value())) {
                entity.lines.add(newLine(entity, line));
                changed = true;
            }
        }
        return changed;
    }

    private static OrderLineJpaEntity newLine(OrderJpaEntity order, OrderLine line) {
        OrderLineJpaEntity entity = new OrderLineJpaEntity();
        entity.order = order;
        entity.sku = line.sku().value();
        entity.productName = line.productName();
        entity.unitPrice = line.unitPrice().amount();
        entity.quantity = Math.toIntExact(line.quantity().value());
        return entity;
    }
}
