package it.esteco.stickyboard.web;

import com.fasterxml.jackson.annotation.JsonTypeName;
import it.esteco.stickyboard.NoteRemoved;

@JsonTypeName("noteRemoved")
public record NoteRemovedJson(NoteJson note, int index) implements ChangeJson {

    public static NoteRemovedJson from(NoteRemoved removed) {
        return new NoteRemovedJson(NoteJson.from(removed.note()), removed.index());
    }
}
