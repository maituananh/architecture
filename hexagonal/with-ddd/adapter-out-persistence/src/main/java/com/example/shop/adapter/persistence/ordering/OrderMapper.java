package com.example.shop.adapter.persistence.ordering;

import com.example.shop.ordering.domain.Order;
import com.example.shop.ordering.domain.OrderLine;
import com.example.shop.ordering.domain.ShippingAddress;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Đổi qua lại giữa {@link Order} của lõi và {@link OrderJpaEntity} của database.
 *
 * <p>Viết tay để thấy rõ dữ liệu đổi hình ở đâu. Đây là cái giá của việc tách hai class.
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
                                                line.sku,
                                                line.productName,
                                                line.unitPrice,
                                                line.quantity))
                        .toList();
        return new Order(
                entity.orderNumber,
                entity.customerEmail,
                new ShippingAddress(
                        address.recipientName(), address.phone(), address.street(), address.city()),
                entity.createdAt,
                lines,
                entity.status,
                entity.total,
                entity.paymentReference,
                entity.version);
    }

    /**
     * Chép mọi thứ của đơn sang entity. Các dòng được ghép theo SKU.
     *
     * @return true nếu có dòng được thêm, xoá hoặc đổi số lượng
     */
    static boolean copy(Order order, OrderJpaEntity entity) {
        ShippingAddress address = order.getShippingAddress();
        entity.orderNumber = order.getOrderNumber();
        entity.status = order.getStatus();
        entity.customerEmail = order.getCustomerEmail();
        entity.shippingAddress =
                new ShippingAddressJpaEmbeddable(
                        address.recipientName(), address.phone(), address.street(), address.city());
        entity.total = order.getTotal();
        entity.paymentReference = order.getPaymentReference();
        entity.createdAt = order.getCreatedAt();
        return copyLines(order, entity);
    }

    /**
     * Sửa danh sách dòng tại chỗ thay vì xoá hết rồi thêm lại: dòng còn thì cập nhật, dòng mất thì xoá,
     * dòng mới thì thêm. Nhờ vậy Hibernate chỉ ghi đúng những gì đã đổi.
     */
    private static boolean copyLines(Order order, OrderJpaEntity entity) {
        Map<String, OrderLine> wanted = new HashMap<>();
        order.getLines().forEach(line -> wanted.put(line.getSku(), line));

        boolean changed = entity.lines.removeIf(existing -> !wanted.containsKey(existing.sku));
        for (OrderLineJpaEntity existing : entity.lines) {
            int quantity = wanted.remove(existing.sku).getQuantity();
            changed |= existing.quantity != quantity;
            existing.quantity = quantity;
        }
        for (OrderLine line : order.getLines()) {
            if (wanted.containsKey(line.getSku())) {
                entity.lines.add(newLine(entity, line));
                changed = true;
            }
        }
        return changed;
    }

    private static OrderLineJpaEntity newLine(OrderJpaEntity order, OrderLine line) {
        OrderLineJpaEntity entity = new OrderLineJpaEntity();
        entity.order = order;
        entity.sku = line.getSku();
        entity.productName = line.getProductName();
        entity.unitPrice = line.getUnitPrice();
        entity.quantity = line.getQuantity();
        return entity;
    }
}
