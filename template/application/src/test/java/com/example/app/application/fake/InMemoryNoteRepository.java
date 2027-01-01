package com.example.app.application.fake;

import com.example.app.application.port.out.NoteRepository;
import com.example.app.domain.Note;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Kho trong bộ nhớ, để thử use case mà không cần database. */
public class InMemoryNoteRepository implements NoteRepository {

    private final Map<UUID, Note> notes = new HashMap<>();
    private boolean broken;

    public void breakSaving() {
        broken = true;
    }

    public int count() {
        return notes.size();
    }

    @Override
    public void save(Note note) {
        if (broken) {
            throw new IllegalStateException("Không lưu được.");
        }
        notes.put(note.id(), note);
    }

    @Override
    public Optional<Note> findById(UUID id) {
        return Optional.ofNullable(notes.get(id));
    }
}
