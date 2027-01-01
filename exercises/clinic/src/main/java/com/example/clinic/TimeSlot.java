package com.example.clinic;

import java.time.LocalTime;

/**
 * Value Object: một khung giờ trong ngày, tính cả giờ bắt đầu, không tính giờ kết thúc.
 *
 * <ul>
 *   <li>Là gì: giá trị không có danh tính; hai khung cùng giờ là như nhau (chương 16).
 *   <li>Vì sao cần: "hai khung có chồng nhau không" là câu hỏi dễ viết sai ở mép. Viết một lần ở đây.
 *   <li>Không có bản without-ddd: đây là bài tập độc lập của sách.
 *   <li>Đọc thêm: chương 25.
 * </ul>
 */
public record TimeSlot(LocalTime start, LocalTime end) {

    public TimeSlot {
        if (!end.isAfter(start)) {
            throw new InvalidTimeSlotException(start, end);
        }
    }

    /** 9:00-9:30 và 9:30-10:00 không chồng, vì mỗi khung không tính giờ kết thúc của nó. */
    boolean overlaps(TimeSlot other) {
        return start.isBefore(other.end) && other.start.isBefore(end);
    }

    boolean contains(TimeSlot other) {
        return !other.start.isBefore(start) && !other.end.isAfter(end);
    }

    @Override
    public String toString() {
        return start + "-" + end;
    }
}
