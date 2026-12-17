package it.esteco.stickyboard;

import java.util.Map;

public record NoteAdded(Note note, int index) implements Change {

    @Override
    public NoteRemoved undo(Map<NoteId, Note> notes) {
        notes.remove(note.id());
        return new NoteRemoved(note, index);
    }
}
