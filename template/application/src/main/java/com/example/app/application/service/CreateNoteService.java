package com.example.app.application.service;

import com.example.app.application.port.in.CreateNoteUseCase;
import com.example.app.application.port.out.NoteAnnouncer;
import com.example.app.application.port.out.NoteRepository;
import com.example.app.application.port.out.TransactionRunner;
import com.example.app.application.view.NoteView;
import com.example.app.domain.Note;
import java.time.Clock;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

/** Tạo ghi chú. Class này chỉ điều phối; quy tắc nằm trong {@link Note}. */
public class CreateNoteService implements CreateNoteUseCase {

    private final NoteRepository notes;
    private final NoteAnnouncer announcer;
    private final TransactionRunner transaction;
    private final Clock clock;

    public CreateNoteService(
            NoteRepository notes,
            NoteAnnouncer announcer,
            TransactionRunner transaction,
            Clock clock) {
        this.notes = notes;
        this.announcer = announcer;
        this.transaction = transaction;
        this.clock = clock;
    }

    @Override
    public NoteView create(CreateNoteCommand command) {
        Note saved =
                transaction.call(
                        () -> {
                            // PostgreSQL giữ tới micro giây. Cắt ở đây để đọc lại không bị lệch.
                            Note note =
                                    new Note(
                                            UUID.randomUUID(),
                                            command.title(),
                                            command.body(),
                                            clock.instant().truncatedTo(ChronoUnit.MICROS));
                            notes.save(note);
                            return note;
                        });
        // Báo tin sau khi đã commit: lưu hỏng thì không có tin nào đi ra.
        announcer.created(saved);
        return NoteView.from(saved);
    }
}
