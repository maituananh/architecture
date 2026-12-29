package com.example.shop.loyalty.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.shop.sharedkernel.Money;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Tài khoản điểm thưởng (D28)")
class LoyaltyAccountTest {

    private static final OrderReference ORDER = new OrderReference("ORD-00000001");

    private final LoyaltyAccount account = LoyaltyAccount.open(new CustomerId("an@example.com"));

    @Test
    @DisplayName("D28: Cứ đủ 10.000đ được 1 điểm, phần lẻ bỏ")
    void givesOnePointPerTenThousand() {
        account.earn(ORDER, new Money(259_999));

        assertThat(account.balance()).isEqualTo(25);
    }

    @Test
    @DisplayName("D28: Nhận cùng một thông báo hai lần chỉ cộng một lần")
    void earnsOncePerOrder() {
        account.earn(ORDER, new Money(200_000));
        account.earn(ORDER, new Money(200_000));

        assertThat(account.balance()).isEqualTo(20);
    }

    @Test
    @DisplayName("D28: Đơn bị huỷ thì mất điểm của đúng đơn đó")
    void removesThePointsOfACancelledOrder() {
        account.earn(ORDER, new Money(200_000));
        account.earn(new OrderReference("ORD-00000002"), new Money(50_000));

        account.revoke(ORDER);

        assertThat(account.balance()).isEqualTo(5);
    }

    @Test
    @DisplayName("D28: Tin huỷ đến trước tin xác nhận thì đơn vẫn không được điểm")
    void ignoresAConfirmationThatArrivesAfterTheCancellation() {
        account.revoke(ORDER);
        account.earn(ORDER, new Money(200_000));

        assertThat(account.balance()).isZero();
    }
}
