package com.example.bikerental;

import java.time.LocalDate;

/** T1: loại xe này không còn chiếc nào trong một ngày của kỳ thuê. */
public class FullyBookedException extends RuntimeException {

    public FullyBookedException(BikeType type, LocalDate day) {
        super("Loại " + type.code() + " đã hết xe ngày " + day + ".");
    }
}
