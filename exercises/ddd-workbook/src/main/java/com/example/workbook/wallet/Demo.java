package com.example.workbook.wallet;

import java.time.LocalDate;
import java.util.Locale;

/** Kể lại chuyện của khách bằng code. Chạy: ./gradlew -q :exercises:ddd-workbook:demo -Pbai=wallet */
public final class Demo {

    public static void main(String[] args) {
        LocalDate monday = LocalDate.of(2027, 1, 4);
        LocalDate tuesday = monday.plusDays(1);
        LocalDate wednesday = monday.plusDays(2);
        Wallet wallet = new Wallet();

        tell(wallet, "Nạp 9.000.000", () -> wallet.topUp(new Money(9_000_000)));
        tell(wallet, "Thứ Hai trả 3.000.000", () -> wallet.pay(new Money(3_000_000), monday));
        tell(wallet, "Thứ Hai trả thêm 2.500.000", () -> wallet.pay(new Money(2_500_000), monday));
        tell(wallet, "Thứ Ba trả 2.500.000", () -> wallet.pay(new Money(2_500_000), tuesday));
        tell(wallet, "Thứ Tư trả 4.000.000", () -> wallet.pay(new Money(4_000_000), wednesday));
        tell(wallet, "Khoá ví", wallet::lock);
        tell(wallet, "Thứ Tư trả 10.000", () -> wallet.pay(new Money(10_000), wednesday));
        tell(wallet, "Nhận lương 8.000.000", () -> wallet.topUp(new Money(8_000_000)));
    }

    /** Làm một việc, rồi in: việc gì, được hay bị từ chối, số dư sau đó. */
    private static void tell(Wallet wallet, String what, Runnable action) {
        String result = "được";
        try {
            action.run();
        } catch (RuleBroken refusal) {
            result = "từ chối, " + refusal.getMessage();
        }
        String balance = String.format(Locale.of("vi", "VN"), "%,d", wallet.balance().dong());
        System.out.printf("%-28s%-40ssố dư %s%n", what, result, balance);
    }
}
