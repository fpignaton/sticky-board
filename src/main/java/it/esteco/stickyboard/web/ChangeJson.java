package it.esteco.stickyboard.web;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import it.esteco.stickyboard.Change;
import it.esteco.stickyboard.NoteAdded;
import it.esteco.stickyboard.NoteMoved;
import it.esteco.stickyboard.NoteRemoved;
import it.esteco.stickyboard.NoteTextEdited;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
public sealed interface ChangeJson permits NoteAddedJson, NoteRemovedJson, NoteMovedJson, NoteTextEditedJson {

    static ChangeJson from(Change change) {
        return switch (change) {
            case NoteAdded added -> NoteAddedJson.from(added);
            case NoteRemoved removed -> NoteRemovedJson.from(removed);
            case NoteMoved moved -> NoteMovedJson.from(moved);
            case NoteTextEdited edited -> NoteTextEditedJson.from(edited);
        };
    }
}
