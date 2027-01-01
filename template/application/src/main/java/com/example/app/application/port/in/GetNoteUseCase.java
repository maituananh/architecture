package com.example.app.application.port.in;

import com.example.app.application.view.NoteView;
import java.util.UUID;

/** Cửa vào: xem một ghi chú. */
public interface GetNoteUseCase {

    NoteView get(UUID id);
}
