package com.example.app.application.port.in;

import com.example.app.application.view.NoteView;

/** Cửa vào: tạo một ghi chú. Web, dòng lệnh hay test đều gọi qua đây. */
public interface CreateNoteUseCase {

    NoteView create(CreateNoteCommand command);

    record CreateNoteCommand(String title, String body) {}
}
