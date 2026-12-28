package com.example.shop.ordering.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.shop.sharedkernel.Money;
import com.example.shop.sharedkernel.Quantity;
import com.example.shop.sharedkernel.Sku;
import java.time.Instant;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Khuyến mãi")
class DiscountServiceTest {

    private final DiscountService discounts = DiscountService.standard();

    @Test
    @DisplayName("D17: GIAM50K cần tổng từ 500.000; 499.999 thì không giảm")
    void flatDiscountNeedsMinimumSubtotal() {
        assertThat(discountedOrder("GIAM50K", 499_999, 1).total()).isEqualTo(new Money(499_999));
        assertThat(discountedOrder("GIAM50K", 500_000, 1).total()).isEqualTo(new Money(450_000));
    }

    @Test
    @DisplayName("D17: GIAM10 giảm 10%, làm tròn xuống đến đồng")
    void percentDiscountRoundsDown() {
        Order order = discountedOrder("GIAM10", 185_185, 3);

        assertThat(order.subtotal()).isEqualTo(new Money(555_555));
        assertThat(order.discount()).isEqualTo(new Money(55_555));
        assertThat(order.total()).isEqualTo(new Money(500_000));
    }

    @Test
    @DisplayName("D25: GIAM10 cần CẢ HAI điều kiện: đủ tiền và có một mặt hàng từ 3 món")
    void percentDiscountNeedsBothConditions() {
        assertThat(discountedOrder("GIAM10", 400_000, 2).discount()).isEqualTo(Money.ZERO);
        assertThat(discountedOrder("GIAM10", 100_000, 3).discount()).isEqualTo(Money.ZERO);
    }

    @Test
    @DisplayName("D17: Mã không tồn tại thì bị từ chối")
    void rejectsUnknownCode() {
        assertThatThrownBy(() -> discounts.requireKnown(new PromotionCode("GIAM99")))
                .isInstanceOf(UnknownPromotionException.class);
    }

    private Order discountedOrder(String code, long unitPrice, long quantity) {
        Order order =
                Order.createDraft(
                        new OrderNumber("ORD-00000001"),
                        new EmailAddress("an@example.com"),
                        new Address("An", "0901234567", "12 Lý Thường Kiệt", "Hà Nội"),
                        Instant.parse("2026-12-28T10:00:00Z"),
                        new PromotionCode(code));
        order.addLine(
                new ProductSnapshot(new Sku("AO"), "Áo", new Money(unitPrice)),
                new Quantity(quantity));
        discounts.reprice(order);
        return order;
    }
}
