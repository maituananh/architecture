package com.example.clinic;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Value Object TimeSlot")
class TimeSlotTest {

    static TimeSlot slot(String start, String end) {
        return new TimeSlot(LocalTime.parse(start), LocalTime.parse(end));
    }

    @Test
    @DisplayName("Hai khung liền nhau không chồng giờ")
    void adjacentSlotsDoNotOverlap() {
        assertThat(slot("09:00", "09:30").overlaps(slot("09:30", "10:00"))).isFalse();
        assertThat(slot("09:30", "10:00").overlaps(slot("09:00", "09:30"))).isFalse();
    }

    @Test
    @DisplayName("Chung một khoảng thời gian là chồng giờ, kể cả khung này nằm trong khung kia")
    void sharingAnyTimeIsAnOverlap() {
        assertThat(slot("09:00", "09:30").overlaps(slot("09:15", "09:45"))).isTrue();
        assertThat(slot("09:15", "09:45").overlaps(slot("09:00", "09:30"))).isTrue();
        assertThat(slot("09:00", "10:00").overlaps(slot("09:15", "09:30"))).isTrue();
    }

    @Test
    @DisplayName("Chứa trọn: trùng mép vẫn tính là nằm trong, lòi ra một phút thì không")
    void containsIncludesTheEdges() {
        TimeSlot hours = slot("08:00", "17:00");

        assertThat(hours.contains(slot("08:00", "17:00"))).isTrue();
        assertThat(hours.contains(slot("07:59", "08:30"))).isFalse();
        assertThat(hours.contains(slot("16:45", "17:01"))).isFalse();
    }

    @Test
    @DisplayName("Giờ kết thúc phải sau giờ bắt đầu")
    void endMustBeAfterStart() {
        assertThatThrownBy(() -> slot("09:00", "09:00")).isInstanceOf(InvalidTimeSlotException.class);
        assertThatThrownBy(() -> slot("09:00", "08:59")).isInstanceOf(InvalidTimeSlotException.class);
    }
}
