package com.example.clinic;

import java.time.LocalTime;

public class InvalidTimeSlotException extends ClinicException {

    public InvalidTimeSlotException(LocalTime start, LocalTime end) {
        super("Giờ kết thúc %s phải sau giờ bắt đầu %s.".formatted(end, start));
    }
}
