package com.example.clinic;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Lịch một ngày của một bác sĩ. Aggregate Root.
 *
 * <ul>
 *   <li>Là gì: cửa duy nhất để đặt và huỷ lịch hẹn của bác sĩ đó trong ngày đó (chương 19).
 *   <li>Vì sao cần: "không chồng giờ" là luật giữa nhiều lịch hẹn, nên phải có một object nhìn thấy
 *       tất cả chúng. Một lịch hẹn đứng riêng không tự kiểm được.
 *   <li>Không có bản without-ddd: đây là bài tập độc lập của sách.
 *   <li>Đọc thêm: chương 25.
 * </ul>
 */
public final class DoctorSchedule {

    private static final Duration CANCEL_NOTICE = Duration.ofHours(2);

    private final DoctorId doctor;
    private final LocalDate day;
    private final TimeSlot workingHours;
    private final List<Appointment> appointments;

    private DoctorSchedule(
            DoctorId doctor, LocalDate day, TimeSlot workingHours, List<Appointment> appointments) {
        this.doctor = doctor;
        this.day = day;
        this.workingHours = workingHours;
        this.appointments = new ArrayList<>(appointments);
    }

    public static DoctorSchedule open(DoctorId doctor, LocalDate day, TimeSlot workingHours) {
        return new DoctorSchedule(doctor, day, workingHours, List.of());
    }

    /** Dựng lại từ dữ liệu đã lưu. */
    public static DoctorSchedule restore(
            DoctorId doctor, LocalDate day, TimeSlot workingHours, List<Appointment> appointments) {
        return new DoctorSchedule(doctor, day, workingHours, appointments);
    }

    public void book(AppointmentId id, PatientId patient, TimeSlot slot) {
        if (!workingHours.contains(slot)) {
            throw new OutsideWorkingHoursException(slot, workingHours);
        }
        if (appointments.stream().anyMatch(booked -> booked.slot().overlaps(slot))) {
            throw new SlotAlreadyTakenException(slot);
        }
        // Trùng mã là lỗi của người gọi, không phải tình huống nghiệp vụ.
        if (appointments.stream().anyMatch(booked -> booked.id().equals(id))) {
            throw new IllegalStateException("Mã lịch hẹn " + id.value() + " đã được dùng.");
        }
        appointments.add(new Appointment(id, patient, slot));
    }

    /** Huỷ xong thì lịch hẹn biến khỏi danh sách, nên giờ đó đặt lại được. */
    public void cancel(AppointmentId id, LocalDateTime now) {
        Appointment appointment =
                appointments.stream()
                        .filter(booked -> booked.id().equals(id))
                        .findFirst()
                        .orElseThrow(() -> new AppointmentNotFoundException(id));
        // Giờ hiện tại do người gọi đưa vào, để luật này thử được mà không phải chỉnh đồng hồ.
        LocalDateTime deadline = day.atTime(appointment.slot().start()).minus(CANCEL_NOTICE);
        if (now.isAfter(deadline)) {
            throw new TooLateToCancelException(appointment.slot());
        }
        appointments.remove(appointment);
    }

    /** Bản chép không sửa được. */
    public List<Appointment> appointments() {
        return List.copyOf(appointments);
    }
}
