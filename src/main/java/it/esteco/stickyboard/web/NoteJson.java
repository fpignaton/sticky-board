package it.esteco.stickyboard.web;

import it.esteco.stickyboard.Note;
import it.esteco.stickyboard.NoteId;

import java.util.Objects;

public record NoteJson(String id, PositionJson position, String text) {

    public NoteJson {
        Objects.requireNonNull(id);
        Objects.requireNonNull(position);
        Objects.requireNonNull(text);
    }

    public static NoteJson from(Note note) {
        return new NoteJson(note.id().value(), PositionJson.from(note.position().value()), note.text().value());
    }

    public Note toNote() {
        return Note.create(new NoteId(id), position.toPosition(), text);
    }
}
