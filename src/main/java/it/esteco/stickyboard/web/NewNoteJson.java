package it.esteco.stickyboard.web;

import it.esteco.stickyboard.Note;
import it.esteco.stickyboard.NoteId;

import java.util.Objects;

public record NewNoteJson(String id, PositionJson position, String text) {

    public NewNoteJson {
        Objects.requireNonNull(id);
        Objects.requireNonNull(position);
        Objects.requireNonNull(text);
    }

    public Note toNote() {
        return Note.create(new NoteId(id), position.toPosition(), text);
    }
}
