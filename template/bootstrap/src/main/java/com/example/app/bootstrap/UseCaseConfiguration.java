package com.example.app.bootstrap;

import com.example.app.application.port.in.CreateNoteUseCase;
import com.example.app.application.port.in.GetNoteUseCase;
import com.example.app.application.port.out.NoteAnnouncer;
import com.example.app.application.port.out.NoteRepository;
import com.example.app.application.port.out.TransactionRunner;
import com.example.app.application.service.CreateNoteService;
import com.example.app.application.service.GetNoteService;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Nơi lắp ráp (composition root): lõi không có annotation, nên bean của nó được tạo ở đây. */
@Configuration
class UseCaseConfiguration {

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    CreateNoteUseCase createNote(
            NoteRepository notes,
            NoteAnnouncer announcer,
            TransactionRunner transaction,
            Clock clock) {
        return new CreateNoteService(notes, announcer, transaction, clock);
    }

    @Bean
    GetNoteUseCase getNote(NoteRepository notes, TransactionRunner transaction) {
        return new GetNoteService(notes, transaction);
    }
}
