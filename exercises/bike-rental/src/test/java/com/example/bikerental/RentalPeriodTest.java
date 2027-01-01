package com.example.bikerental;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Value Object RentalPeriod")
class RentalPeriodTest {

    /** Kỳ thuê trong tháng 2 năm 2027, ghi cho gọn: từ ngày, tới ngày. */
    static RentalPeriod february(int from, int to) {
        return new RentalPeriod(LocalDate.of(2027, 2, from), LocalDate.of(2027, 2, to));
    }

    @Test
    @DisplayName("T2: Ngày nhận và ngày trả đều tính, nên nhận 5 trả 6 là hai ngày")
    void countsBothEnds() {
        assertThat(february(5, 6).days())
                .containsExactly(LocalDate.of(2027, 2, 5), LocalDate.of(2027, 2, 6));
    }

    @Test
    @DisplayName("T2: Nhận và trả trong cùng một ngày là một ngày")
    void mayLastOneDay() {
        assertThat(february(5, 5).days()).containsExactly(LocalDate.of(2027, 2, 5));
    }

    @Test
    @DisplayName("Ngày trả không được đứng trước ngày nhận")
    void rejectsAReturnBeforeThePickUp() {
        assertThatThrownBy(() -> february(6, 5)).isInstanceOf(IllegalArgumentException.class);
    }
}
