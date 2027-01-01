package com.example.bikerental;

import java.time.LocalDate;
import java.util.List;

/**
 * Value Object: kỳ thuê, tính cả ngày nhận lẫn ngày trả (T2).
 *
 * <ul>
 *   <li>Là gì: giá trị không có danh tính; hai kỳ cùng ngày là như nhau (chương 16).
 *   <li>Vì sao cần: "nhận 5 trả 6 là mấy ngày" mỗi người đếm một kiểu. Viết cách đếm của tiệm một lần ở đây.
 *   <li>Không có bản without-ddd: đây là bài mẫu độc lập của sách.
 *   <li>Đọc thêm: chương 24.
 * </ul>
 */
public record RentalPeriod(LocalDate from, LocalDate to) {

    public RentalPeriod {
        if (to.isBefore(from)) {
            throw new IllegalArgumentException("Ngày trả " + to + " đứng trước ngày nhận " + from + ".");
        }
    }

    public List<LocalDate> days() {
        return from.datesUntil(to.plusDays(1)).toList();
    }

    boolean includes(LocalDate day) {
        return !day.isBefore(from) && !day.isAfter(to);
    }
}
