package com.example.app.application.service;

import com.example.app.application.port.in.GetNoteUseCase;
import com.example.app.application.port.out.NoteRepository;
import com.example.app.application.port.out.TransactionRunner;
import com.example.app.application.view.NoteView;
import com.example.app.domain.NoteNotFoundException;
import java.util.UUID;

public class GetNoteService implements GetNoteUseCase {

    private final NoteRepository notes;
    private final TransactionRunner transaction;

    public GetNoteService(NoteRepository notes, TransactionRunner transaction) {
        this.notes = notes;
        this.transaction = transaction;
    }

    @Override
    public NoteView get(UUID id) {
        return transaction.call(
                () ->
                        notes.findById(id)
                                .map(NoteView::from)
                                .orElseThrow(() -> new NoteNotFoundException(id)));
    }
}
