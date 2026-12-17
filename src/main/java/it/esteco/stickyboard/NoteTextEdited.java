package it.esteco.stickyboard;

import java.util.Map;

public record NoteTextEdited(NoteId id, String from, String to) implements Change {

    @Override
    public NoteTextEdited undo(Map<NoteId, Note> notes) {
        notes.put(id, notes.get(id).withText(from));
        return new NoteTextEdited(id, to, from);
    }
}
