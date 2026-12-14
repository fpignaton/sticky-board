package it.esteco.stickyboard.web;

import it.esteco.stickyboard.Note;
import it.esteco.stickyboard.NoteId;
import it.esteco.stickyboard.Position;

import java.util.Objects;

public record NoteJson(String id, Position position, String text) {

    public NoteJson {
        Objects.requireNonNull(id);
        Objects.requireNonNull(position);
        Objects.requireNonNull(text);
    }

    public static NoteJson from(Note note) {
        return new NoteJson(note.id().value(), note.position(), note.text());
    }

    public Note toNote() {
        return new Note(new NoteId(id), position, text);
    }
}
