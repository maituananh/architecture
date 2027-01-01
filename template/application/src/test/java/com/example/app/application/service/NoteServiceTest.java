package com.example.app.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.app.application.fake.InMemoryNoteRepository;
import com.example.app.application.port.in.CreateNoteUseCase.CreateNoteCommand;
import com.example.app.application.port.out.TransactionRunner;
import com.example.app.application.view.NoteView;
import com.example.app.domain.InvalidNoteException;
import com.example.app.domain.NoteNotFoundException;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Use case của ghi chú")
class NoteServiceTest {

    private static final Instant NOW = Instant.parse("2027-01-01T08:00:00Z");

    private final InMemoryNoteRepository notes = new InMemoryNoteRepository();
    private final List<String> journal = new ArrayList<>();

    private final TransactionRunner transaction =
            new TransactionRunner() {
                @Override
                public <T> T call(Supplier<T> work) {
                    journal.add("mở transaction");
                    T result = work.get();
                    journal.add("commit");
                    return result;
                }
            };

    private final CreateNoteService create =
            new CreateNoteService(
                    notes,
                    note -> journal.add("báo tin: " + note.title()),
                    transaction,
                    Clock.fixed(NOW, ZoneOffset.UTC));

    private final GetNoteService get = new GetNoteService(notes, transaction);

    @Test
    @DisplayName("Tạo xong thì xem lại được đúng ghi chú đó")
    void createsANoteThatCanBeReadBack() {
        NoteView created = create.create(new CreateNoteCommand("Mua sữa", "Hai hộp"));

        assertThat(get.get(created.id())).isEqualTo(created);
        assertThat(created.createdAt()).isEqualTo(NOW);
    }

    @Test
    @DisplayName("Chỉ báo tin sau khi đã commit")
    void announcesOnlyAfterCommit() {
        create.create(new CreateNoteCommand("Mua sữa", ""));

        assertThat(journal).containsExactly("mở transaction", "commit", "báo tin: Mua sữa");
    }

    @Test
    @DisplayName("Lưu hỏng thì không báo tin")
    void doesNotAnnounceWhenSavingFails() {
        notes.breakSaving();

        assertThatThrownBy(() -> create.create(new CreateNoteCommand("Mua sữa", "")))
                .isInstanceOf(IllegalStateException.class);
        assertThat(journal).containsExactly("mở transaction");
    }

    @Test
    @DisplayName("Không có tiêu đề thì không lưu gì")
    void rejectsABlankTitle() {
        assertThatThrownBy(() -> create.create(new CreateNoteCommand("  ", "x")))
                .isInstanceOf(InvalidNoteException.class);
        assertThat(notes.count()).isZero();
    }

    @Test
    @DisplayName("Xem mã không tồn tại thì báo không có")
    void reportsAnUnknownNote() {
        assertThatThrownBy(() -> get.get(UUID.randomUUID()))
                .isInstanceOf(NoteNotFoundException.class);
    }
}
