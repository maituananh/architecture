package com.example.clinic;

public class TooLateToCancelException extends ClinicException {

    public TooLateToCancelException(TimeSlot slot) {
        super("Chỉ huỷ được khi còn ít nhất 2 giờ trước lịch hẹn " + slot + ".");
    }
}
