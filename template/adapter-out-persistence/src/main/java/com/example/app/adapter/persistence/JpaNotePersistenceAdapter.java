package com.example.app.adapter.persistence;

import com.example.app.application.port.out.NoteRepository;
import com.example.app.domain.Note;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

/** Cắm JPA vào cửa {@link NoteRepository}. */
@Component
class JpaNotePersistenceAdapter implements NoteRepository {

    private final NoteJpaRepository rows;

    JpaNotePersistenceAdapter(NoteJpaRepository rows) {
        this.rows = rows;
    }

    @Override
    public void save(Note note) {
        // Mã do ứng dụng cấp, nên JPA hỏi database "đã có chưa" trước khi thêm: tốn một câu select.
        // Bảng ghi nhiều thì cho entity hiện thực Persistable để bỏ câu đó.
        rows.save(NoteJpaEntity.from(note));
    }

    @Override
    public Optional<Note> findById(UUID id) {
        return rows.findById(id).map(NoteJpaEntity::toDomain);
    }
}
