package com.example.clinic;

public class SlotAlreadyTakenException extends ClinicException {

    public SlotAlreadyTakenException(TimeSlot slot) {
        super("Khung " + slot + " đã có người đặt.");
    }
}
