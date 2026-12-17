package it.esteco.stickyboard.web;

import com.fasterxml.jackson.annotation.JsonTypeName;
import it.esteco.stickyboard.NoteAdded;

@JsonTypeName("noteAdded")
public record NoteAddedJson(NoteJson note, int index) implements ChangeJson {

    public static NoteAddedJson from(NoteAdded added) {
        return new NoteAddedJson(NoteJson.from(added.note()), added.index());
    }
}
