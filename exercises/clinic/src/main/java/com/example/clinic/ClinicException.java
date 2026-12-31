package com.example.clinic;

/** Gốc của mọi lỗi nghiệp vụ của phòng khám. */
public abstract class ClinicException extends RuntimeException {

    protected ClinicException(String message) {
        super(message);
    }
}
