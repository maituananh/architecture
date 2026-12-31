package com.example.clinic;

public class AppointmentNotFoundException extends ClinicException {

    public AppointmentNotFoundException(AppointmentId id) {
        super("Không có lịch hẹn " + id.value() + ".");
    }
}
