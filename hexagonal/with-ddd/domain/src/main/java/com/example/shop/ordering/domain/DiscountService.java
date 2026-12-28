package com.example.shop.ordering.domain;

import com.example.shop.sharedkernel.Money;
import com.example.shop.sharedkernel.Quantity;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Tính giảm giá cho đơn.
 *
 * <p>Class mẫu của khái niệm DOMAIN SERVICE (case D17).
 *
 * <ul>
 *   <li>Là gì: quy tắc nghiệp vụ cần nhiều object và không thuộc riêng object nào. Ở đây cần đơn hàng và
 *       danh sách các chương trình đang chạy.
 *   <li>Vì sao không đặt trong {@link Order}: đơn hàng không nên biết cửa hàng đang có những chương trình
 *       nào.
 *   <li>Khác Application Service: class này chứa quy tắc, không biết database, transaction hay port.
 *   <li>Without-ddd: không có khuyến mãi. Cách thường gặp là tính giảm giá ngay trong {@code
 *       OrderService}, lẫn với đọc và lưu dữ liệu.
 * </ul>
 */
public class DiscountService {

    private final Map<PromotionCode, Promotion> promotions;

    public DiscountService(List<Promotion> promotions) {
        this.promotions =
                promotions.stream()
                        .collect(Collectors.toMap(Promotion::code, Function.identity()));
    }

    /** Hai chương trình đang chạy. */
    public static DiscountService standard() {
        Money halfMillion = new Money(500_000);
        return new DiscountService(
                List.of(
                        new Promotion(
                                new PromotionCode("GIAM10"),
                                new MinimumSubtotal(halfMillion)
                                        .and(new MinimumQuantity(new Quantity(3))),
                                new Discount.PercentOff(10)),
                        new Promotion(
                                new PromotionCode("GIAM50K"),
                                new MinimumSubtotal(halfMillion),
                                new Discount.AmountOff(new Money(50_000)))));
    }

    public void requireKnown(PromotionCode code) {
        find(code);
    }

    /** Tính lại phần giảm sau khi các dòng của đơn đổi. Đơn không có mã thì không làm gì. */
    public void reprice(Order order) {
        order.promotionCode()
                .ifPresent(code -> order.applyDiscount(find(code).discountFor(order)));
    }

    private Promotion find(PromotionCode code) {
        Promotion promotion = promotions.get(code);
        if (promotion == null) {
            throw new UnknownPromotionException(code.value());
        }
        return promotion;
    }
}
