package com.example.app.adapter.persistence;

import com.example.app.domain.Note;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/** Hình dạng của ghi chú trong database. Không ra khỏi package này. */
@Entity
@Table(name = "notes")
class NoteJpaEntity {

    @Id private UUID id;

    private String title;

    private String body;

    @Column(name = "created_at")
    private Instant createdAt;

    protected NoteJpaEntity() {}

    static NoteJpaEntity from(Note note) {
        NoteJpaEntity entity = new NoteJpaEntity();
        entity.id = note.id();
        entity.title = note.title();
        entity.body = note.body();
        entity.createdAt = note.createdAt();
        return entity;
    }

    Note toDomain() {
        return new Note(id, title, body, createdAt);
    }
}
