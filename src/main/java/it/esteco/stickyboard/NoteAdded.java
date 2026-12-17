package it.esteco.stickyboard;

import java.util.Map;

public record NoteAdded(NoteId id) {

    NoteRemoved undo(Map<NoteId, Note> notes) {
        notes.remove(id);
        return new NoteRemoved(id);
    }
}
