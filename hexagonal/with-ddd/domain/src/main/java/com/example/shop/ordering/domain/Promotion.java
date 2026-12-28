package com.example.shop.ordering.domain;

import com.example.shop.sharedkernel.Money;

/**
 * Một chương trình khuyến mãi: điều kiện nào thì giảm thế nào.
 *
 * <p>Class mẫu của khái niệm POLICY (case D17).
 *
 * <ul>
 *   <li>Là gì: một quy tắc kinh doanh đóng thành object, thay được mà không đụng tới phần còn lại.
 *   <li>Vì sao cần: khuyến mãi đổi theo mùa. Thêm một chương trình là thêm một {@code Promotion}, không
 *       sửa {@link Order}.
 * </ul>
 */
public record Promotion(PromotionCode code, OrderSpecification condition, Discount discount) {

    public Money discountFor(Order order) {
        return condition.isSatisfiedBy(order) ? discount.on(order.subtotal()) : Money.ZERO;
    }
}
