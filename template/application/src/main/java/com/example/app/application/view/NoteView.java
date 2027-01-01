package com.example.app.application.view;

import com.example.app.domain.Note;
import java.time.Instant;
import java.util.UUID;

/** Dữ liệu một ghi chú mà use case trả ra ngoài. */
public record NoteView(UUID id, String title, String body, Instant createdAt) {

    public static NoteView from(Note note) {
        return new NoteView(note.id(), note.title(), note.body(), note.createdAt());
    }
}
