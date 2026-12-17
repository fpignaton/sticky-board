package it.esteco.stickyboard;

import java.util.Map;

public record NoteMoved(NoteId id, Position from, Position to) implements Change {

    @Override
    public NoteMoved undo(Map<NoteId, Note> notes) {
        notes.put(id, notes.get(id).moveTo(from));
        return new NoteMoved(id, to, from);
    }
}
