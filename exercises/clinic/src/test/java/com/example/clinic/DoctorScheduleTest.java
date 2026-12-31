package com.example.clinic;

import static com.example.clinic.TimeSlotTest.slot;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Aggregate DoctorSchedule")
class DoctorScheduleTest {

    private static final LocalDate DAY = LocalDate.of(2027, 1, 4);

    private final DoctorSchedule schedule =
            DoctorSchedule.open(new DoctorId("BS-LAN"), DAY, slot("08:00", "17:00"));

    private void book(String id, String start, String end) {
        schedule.book(new AppointmentId(id), new PatientId("BN-" + id), slot(start, end));
    }

    private List<String> bookedIds() {
        return schedule.appointments().stream().map(a -> a.id().value()).toList();
    }

    @Test
    @DisplayName("Hai lịch hẹn chồng giờ thì cái sau bị từ chối, danh sách giữ nguyên")
    void rejectsAnOverlappingAppointment() {
        book("1", "09:00", "09:30");

        assertThatThrownBy(() -> book("2", "09:15", "09:45"))
                .isInstanceOf(SlotAlreadyTakenException.class);
        assertThat(bookedIds()).containsExactly("1");
    }

    @Test
    @DisplayName("Hai lịch hẹn liền nhau đều được nhận")
    void acceptsAdjacentAppointments() {
        book("1", "09:00", "09:30");
        book("2", "09:30", "10:00");
        book("3", "08:30", "09:00");

        assertThat(bookedIds()).containsExactly("1", "2", "3");
    }

    @Test
    @DisplayName("Lịch hẹn phải nằm trọn trong giờ làm việc")
    void rejectsAppointmentsOutsideWorkingHours() {
        assertThatThrownBy(() -> book("1", "16:45", "17:15"))
                .isInstanceOf(OutsideWorkingHoursException.class);
        assertThatThrownBy(() -> book("2", "07:45", "08:15"))
                .isInstanceOf(OutsideWorkingHoursException.class);
        assertThat(bookedIds()).isEmpty();
    }

    @Test
    @DisplayName("Mã lịch hẹn đã dùng trong ngày thì không dùng lại")
    void rejectsADuplicateId() {
        book("1", "09:00", "09:30");

        assertThatThrownBy(() -> book("1", "10:00", "10:30"))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    @DisplayName("Còn đúng 2 giờ thì vẫn huỷ được")
    void cancelsExactlyTwoHoursAhead() {
        book("1", "09:00", "09:30");

        schedule.cancel(new AppointmentId("1"), DAY.atTime(7, 0));

        assertThat(bookedIds()).isEmpty();
    }

    @Test
    @DisplayName("Còn chưa đủ 2 giờ thì không huỷ được, lịch hẹn vẫn còn")
    void refusesALateCancellation() {
        book("1", "09:00", "09:30");

        assertThatThrownBy(() -> schedule.cancel(new AppointmentId("1"), DAY.atTime(7, 1)))
                .isInstanceOf(TooLateToCancelException.class);
        assertThat(bookedIds()).containsExactly("1");
    }

    @Test
    @DisplayName("Huỷ từ hôm trước luôn được, huỷ sau ngày hẹn thì không")
    void countsTheDayAsWellAsTheTime() {
        book("1", "09:00", "09:30");
        book("2", "10:00", "10:30");

        schedule.cancel(new AppointmentId("1"), DAY.minusDays(1).atTime(23, 0));
        assertThatThrownBy(
                        () -> schedule.cancel(new AppointmentId("2"), DAY.plusDays(1).atTime(1, 0)))
                .isInstanceOf(TooLateToCancelException.class);
        assertThat(bookedIds()).containsExactly("2");
    }

    @Test
    @DisplayName("Huỷ xong thì đặt lại được đúng giờ đó")
    void freesTheSlotAfterCancelling() {
        book("1", "09:00", "09:30");
        schedule.cancel(new AppointmentId("1"), DAY.atTime(6, 0));

        book("2", "09:00", "09:30");

        assertThat(bookedIds()).containsExactly("2");
    }

    @Test
    @DisplayName("Huỷ một lịch hẹn không có thì báo lỗi")
    void reportsAnUnknownAppointment() {
        assertThatThrownBy(() -> schedule.cancel(new AppointmentId("99"), DAY.atTime(6, 0)))
                .isInstanceOf(AppointmentNotFoundException.class);
    }

    /**
     * Test này PASS, và đó là bài học: hai bản của cùng một lịch không biết gì về nhau. Aggregate giữ
     * đúng luật trong bộ nhớ, còn khi lưu vẫn cần khoá (chương 21).
     */
    @Test
    @DisplayName("Hai lễ tân cầm hai bản của cùng một lịch đều đặt được 9:00")
    void twoCopiesBothAcceptTheSameSlot() {
        TimeSlot hours = slot("08:00", "17:00");
        DoctorSchedule first = DoctorSchedule.restore(new DoctorId("BS-LAN"), DAY, hours, List.of());
        DoctorSchedule second =
                DoctorSchedule.restore(new DoctorId("BS-LAN"), DAY, hours, List.of());

        first.book(new AppointmentId("1"), new PatientId("BN-AN"), slot("09:00", "09:30"));
        second.book(new AppointmentId("2"), new PatientId("BN-BINH"), slot("09:00", "09:30"));

        assertThat(first.appointments()).hasSize(1);
        assertThat(second.appointments()).hasSize(1);
    }

    @Test
    @DisplayName("Danh sách lịch hẹn không sửa được từ ngoài")
    void appointmentsCannotBeChangedFromOutside() {
        book("1", "09:00", "09:30");

        assertThatThrownBy(() -> schedule.appointments().clear())
                .isInstanceOf(UnsupportedOperationException.class);
    }
}
