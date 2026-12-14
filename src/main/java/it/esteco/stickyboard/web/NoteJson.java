package it.esteco.stickyboard.web;

import it.esteco.stickyboard.Note;

import java.util.function.Function;

public record NoteJson(String id, VersionedJson<PositionJson> position, VersionedJson<String> text) {

    public static NoteJson from(Note note) {
        return new NoteJson(
                note.id().value(),
                VersionedJson.from(note.position(), PositionJson::from),
                VersionedJson.from(note.text(), Function.identity()));
    }
}
