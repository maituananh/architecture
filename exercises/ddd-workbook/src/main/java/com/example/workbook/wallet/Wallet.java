package com.example.workbook.wallet;

import java.time.LocalDate;

/**
 * Một chiếc ví. Aggregate root: muốn đổi số dư thì phải đi qua nó, không có cửa nào khác.
 *
 * <p>Nó giữ đúng ba thứ mà L1, L2, L3 cần nhìn. Lịch sử giao dịch không luật nào đọc, nên nằm ngoài.
 */
public final class Wallet {

    private static final Money DAILY_LIMIT = new Money(5_000_000);

    private Money balance = Money.ZERO;
    private DailySpending spending = new DailySpending(LocalDate.MIN, Money.ZERO);
    private boolean locked;

    /** Không có câu if nào ở đây, và đó là chủ ý: ví khoá vẫn phải nhận tiền (L3). */
    public void topUp(Money amount) {
        balance = balance.plus(amount);
    }

    /** Kiểm hết các luật rồi mới đổi số liệu, nên bị từ chối thì ví còn nguyên như cũ. */
    public void pay(Money amount, LocalDate today) {
        if (locked) {
            throw new RuleBroken("L3: Ví đang khoá");
        }
        Money spentToday = spending.totalOn(today).plus(amount);
        if (spentToday.isMoreThan(DAILY_LIMIT)) {
            throw new RuleBroken("L2: Quá mức tiêu trong ngày");
        }
        if (amount.isMoreThan(balance)) {
            throw new RuleBroken("L1: Ví không đủ tiền");
        }
        balance = balance.minus(amount);
        spending = new DailySpending(today, spentToday);
    }

    public void lock() {
        locked = true;
    }

    public Money balance() {
        return balance;
    }
}
