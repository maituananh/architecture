package com.example.clinic;

public class OutsideWorkingHoursException extends ClinicException {

    public OutsideWorkingHoursException(TimeSlot slot, TimeSlot workingHours) {
        super("Khung %s không nằm trọn trong giờ làm việc %s.".formatted(slot, workingHours));
    }
}
