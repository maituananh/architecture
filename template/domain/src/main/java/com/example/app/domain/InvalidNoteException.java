package com.example.app.domain;

/** Dữ liệu phạm quy tắc của ghi chú. */
public class InvalidNoteException extends RuntimeException {

    public InvalidNoteException(String message) {
        super(message);
    }
}
