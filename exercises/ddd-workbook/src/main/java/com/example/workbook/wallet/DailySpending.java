package com.example.workbook.wallet;

import java.time.LocalDate;

/**
 * Tiền đã tiêu trong một ngày. Value object.
 *
 * <p>Sang ngày khác thì tự tính lại từ 0, nên không cần tác vụ nào chạy lúc nửa đêm để xoá số cũ.
 */
record DailySpending(LocalDate day, Money total) {

    Money totalOn(LocalDate today) {
        return day.equals(today) ? total : Money.ZERO;
    }
}
