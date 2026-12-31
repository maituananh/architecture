package com.example.clinic;

/** Một lịch hẹn. Chỉ được tạo và bỏ qua {@link DoctorSchedule}. */
public record Appointment(AppointmentId id, PatientId patient, TimeSlot slot) {}
