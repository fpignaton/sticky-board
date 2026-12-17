package it.esteco.stickyboard.web;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import it.esteco.stickyboard.Change;
import it.esteco.stickyboard.NoteAdded;
import it.esteco.stickyboard.NoteRemoved;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
public sealed interface ChangeJson permits NoteAddedJson, NoteRemovedJson {

    static ChangeJson from(Change change) {
        return switch (change) {
            case NoteAdded added -> NoteAddedJson.from(added);
            case NoteRemoved removed -> NoteRemovedJson.from(removed);
        };
    }
}
