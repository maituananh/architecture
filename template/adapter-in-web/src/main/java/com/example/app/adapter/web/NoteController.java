package com.example.app.adapter.web;

import com.example.app.adapter.web.dto.CreateNoteRequest;
import com.example.app.application.port.in.CreateNoteUseCase;
import com.example.app.application.port.in.CreateNoteUseCase.CreateNoteCommand;
import com.example.app.application.port.in.GetNoteUseCase;
import com.example.app.application.view.NoteView;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notes")
class NoteController {

    private final CreateNoteUseCase createNote;
    private final GetNoteUseCase getNote;

    NoteController(CreateNoteUseCase createNote, GetNoteUseCase getNote) {
        this.createNote = createNote;
        this.getNote = getNote;
    }

    @PostMapping
    ResponseEntity<NoteView> create(@Valid @RequestBody CreateNoteRequest request) {
        NoteView note = createNote.create(new CreateNoteCommand(request.title(), request.body()));
        return ResponseEntity.created(URI.create("/api/notes/" + note.id())).body(note);
    }

    @GetMapping("/{id}")
    NoteView get(@PathVariable UUID id) {
        return getNote.get(id);
    }
}
