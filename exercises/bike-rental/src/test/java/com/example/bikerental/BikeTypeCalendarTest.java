package com.example.bikerental;

import static com.example.bikerental.RentalPeriodTest.february;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Aggregate BikeTypeCalendar")
class BikeTypeCalendarTest {

    /** Tiệm có hai chiếc xe ga. */
    private final BikeTypeCalendar scooters = new BikeTypeCalendar(new BikeType("XE-GA"), 2);

    private void hold(String rental, int from, int to) {
        scooters.hold(new RentalCode(rental), february(from, to));
    }

    private static LocalDate day(int dayOfFebruary) {
        return LocalDate.of(2027, 2, dayOfFebruary);
    }

    @Test
    @DisplayName("T1: Hết xe dù chỉ một ngày trong kỳ thì không nhận, và lịch giữ nguyên")
    void rejectsWhenOneDayIsFull() {
        hold("D1", 5, 6);
        hold("D2", 6, 8);

        // Ngày 5 còn một chiếc, nhưng ngày 6 đã kín.
        assertThatThrownBy(() -> hold("D3", 5, 6))
                .isInstanceOf(FullyBookedException.class)
                .hasMessageContaining("2027-02-06");
        assertThat(scooters.freeOn(day(5))).isEqualTo(1);
    }

    @Test
    @DisplayName("T1, T2: Xe trả ngày 6 thì ngày 7 cho người khác thuê được")
    void reusesABikeTheDayAfterItsReturn() {
        hold("D1", 5, 6);
        hold("D2", 5, 6);

        assertThatCode(() -> hold("D3", 7, 8)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Huỷ đơn thì chỗ đó đặt lại được")
    void releasesAHold() {
        hold("D1", 5, 6);
        hold("D2", 5, 6);

        scooters.release(new RentalCode("D1"));

        assertThatCode(() -> hold("D3", 5, 6)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("T4: Xe vào xưởng thì những ngày đó bớt một chiếc")
    void countsBikesInTheWorkshop() {
        scooters.recordWorkshopStay(new PlateNumber("49-B1 111.11"), february(5, 6));
        hold("D1", 5, 6);

        assertThatThrownBy(() -> hold("D2", 6, 7)).isInstanceOf(FullyBookedException.class);
    }

    @Test
    @DisplayName("T4: Đã kín mà xe vào xưởng thì không từ chối được, chỉ báo ngày nào thiếu xe")
    void reportsShortDaysInsteadOfRefusingABrokenBike() {
        hold("D1", 5, 7);
        hold("D2", 5, 6);

        scooters.recordWorkshopStay(new PlateNumber("49-B1 111.11"), february(6, 8));

        assertThat(scooters.shortDays()).containsExactly(day(6));
    }

    @Test
    @DisplayName("Một mã đơn không giữ chỗ hai lần")
    void rejectsADuplicateRental() {
        hold("D1", 5, 6);

        assertThatThrownBy(() -> hold("D1", 10, 11)).isInstanceOf(IllegalStateException.class);
    }
}
