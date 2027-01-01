package com.example.app.application.port.out;

import com.example.app.domain.Note;

/** Cửa ra: báo cho bên ngoài biết có ghi chú mới. */
public interface NoteAnnouncer {

    void created(Note note);
}
