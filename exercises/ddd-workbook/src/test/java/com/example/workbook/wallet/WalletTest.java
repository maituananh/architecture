package com.example.workbook.wallet;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Bài 1. Ví điện tử")
class WalletTest {

    private static final LocalDate MONDAY = LocalDate.of(2027, 1, 4);
    private static final LocalDate TUESDAY = MONDAY.plusDays(1);

    private final Wallet wallet = new Wallet();

    private void topUp(long dong) {
        wallet.topUp(new Money(dong));
    }

    private void pay(long dong, LocalDate day) {
        wallet.pay(new Money(dong), day);
    }

    private void assertRefused(String rule, long dong, LocalDate day) {
        Money before = wallet.balance();

        assertThatThrownBy(() -> pay(dong, day)).isInstanceOf(RuleBroken.class).hasMessageStartingWith(rule + ":");
        assertThat(wallet.balance()).as("bị từ chối thì số dư còn nguyên").isEqualTo(before);
    }

    @Test
    @DisplayName("L1: Trả nhiều hơn số dư thì bị từ chối, trả hết sạch thì được")
    void neverGoesBelowZero() {
        topUp(100_000);

        assertRefused("L1", 100_001, MONDAY);
        pay(100_000, MONDAY);

        assertThat(wallet.balance()).isEqualTo(Money.ZERO);
    }

    @Test
    @DisplayName("L2: Một ngày tiêu tới đúng 5.000.000đ thì được, thêm 1đ thì không")
    void spendsUpToTheDailyLimit() {
        topUp(9_000_000);
        pay(3_000_000, MONDAY);
        pay(2_000_000, MONDAY);

        assertRefused("L2", 1, MONDAY);
    }

    @Test
    @DisplayName("L2: Sang ngày mới thì mức tiêu tính lại từ đầu")
    void startsOverTheNextDay() {
        topUp(9_000_000);
        pay(5_000_000, MONDAY);

        pay(4_000_000, TUESDAY);

        assertThat(wallet.balance()).isEqualTo(Money.ZERO);
    }

    @Test
    @DisplayName("L3: Ví khoá thì không tiêu được")
    void doesNotPayWhenLocked() {
        topUp(100_000);
        wallet.lock();

        assertRefused("L3", 10_000, MONDAY);
    }

    @Test
    @DisplayName("L3: Ví khoá vẫn nhận tiền")
    void stillReceivesMoneyWhenLocked() {
        wallet.lock();

        topUp(8_000_000);

        assertThat(wallet.balance()).isEqualTo(new Money(8_000_000));
    }
}
