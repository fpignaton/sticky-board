package it.esteco.stickyboard.web;

import it.esteco.stickyboard.Note;

import java.util.function.Function;

public record VersionedNoteJson(String id, VersionedJson<PositionJson> position, VersionedJson<String> text) {

    public static VersionedNoteJson from(Note note) {
        return new VersionedNoteJson(
                note.id().value(),
                VersionedJson.from(note.position(), PositionJson::from),
                VersionedJson.from(note.text(), Function.identity()));
    }
}
