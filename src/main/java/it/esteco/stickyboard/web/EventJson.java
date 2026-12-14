package it.esteco.stickyboard.web;

import com.fasterxml.jackson.annotation.JsonInclude;
import it.esteco.stickyboard.BoardEvent;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record EventJson(String type, VersionedNoteJson note, String id) {

    public static EventJson from(BoardEvent event) {
        return switch (event) {
            case BoardEvent.NoteChanged changed -> new EventJson("noteChanged", VersionedNoteJson.from(changed.note()), null);
            case BoardEvent.NoteRemoved removed -> new EventJson("noteRemoved", null, removed.id().value());
        };
    }
}
