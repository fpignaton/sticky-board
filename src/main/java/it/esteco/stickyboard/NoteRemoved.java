package it.esteco.stickyboard;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public record NoteRemoved(Note note, int index) implements Change {

    @Override
    public NoteAdded undo(Map<NoteId, Note> notes) {
        List<Note> ordered = new ArrayList<>(notes.values());
        ordered.add(index, note);
        notes.clear();
        ordered.forEach(each -> notes.put(each.id(), each));
        return new NoteAdded(note, index);
    }
}
