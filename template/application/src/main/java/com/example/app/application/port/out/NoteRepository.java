package com.example.app.application.port.out;

import com.example.app.domain.Note;
import java.util.Optional;
import java.util.UUID;

/** Cửa ra: cất và lấy ghi chú. Lõi không biết phía sau là database nào. */
public interface NoteRepository {

    void save(Note note);

    Optional<Note> findById(UUID id);
}
