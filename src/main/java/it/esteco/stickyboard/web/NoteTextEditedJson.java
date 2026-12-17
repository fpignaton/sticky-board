package it.esteco.stickyboard.web;

import com.fasterxml.jackson.annotation.JsonTypeName;
import it.esteco.stickyboard.NoteTextEdited;

@JsonTypeName("noteTextEdited")
public record NoteTextEditedJson(String id, String from, String to) implements ChangeJson {

    public static NoteTextEditedJson from(NoteTextEdited edited) {
        return new NoteTextEditedJson(edited.id().value(), edited.from(), edited.to());
    }
}
