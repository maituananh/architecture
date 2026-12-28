package com.example.shop.ordering.domain;

/**
 * Một điều kiện của đơn hàng, có tên và ghép được với nhau.
 *
 * <p>Class mẫu của khái niệm SPECIFICATION (case D25).
 *
 * <ul>
 *   <li>Là gì: một câu hỏi đúng/sai về đơn, đóng thành object: {@link MinimumSubtotal},
 *       {@link MinimumQuantity}.
 *   <li>Vì sao cần: chương trình khuyến mãi ghép điều kiện theo nhiều cách. Ghép object bằng
 *       {@code and} thì không phải viết thêm một chuỗi {@code if} cho mỗi cách ghép.
 *   <li>Without-ddd: không có khuyến mãi. Cách thường gặp là vài câu {@code if} trong service.
 * </ul>
 */
@FunctionalInterface
public interface OrderSpecification {

    boolean isSatisfiedBy(Order order);

    default OrderSpecification and(OrderSpecification other) {
        return order -> isSatisfiedBy(order) && other.isSatisfiedBy(order);
    }
}
