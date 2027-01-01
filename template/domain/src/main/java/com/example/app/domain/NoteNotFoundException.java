package com.example.app.domain;

import java.util.UUID;

/** Không có ghi chú mang mã này. */
public class NoteNotFoundException extends RuntimeException {

    public NoteNotFoundException(UUID id) {
        super("Không có ghi chú " + id + ".");
    }
}
