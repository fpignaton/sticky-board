package it.esteco.stickyboard;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Board {

    private final Map<NoteId, Note> notes = new LinkedHashMap<>();

    public synchronized void add(Note note) {
        if (notes.containsKey(note.id())) {
            throw new DuplicateNoteException(note.id());
        }
        notes.put(note.id(), note);
    }

    public synchronized void remove(NoteId id) {
        if (notes.remove(id) == null) {
            throw new UnknownNoteException(id);
        }
    }

    public synchronized void move(NoteId id, Position position) {
        notes.put(id, getNote(id).moveTo(position));
    }

    public synchronized void editText(NoteId id, String text) {
        notes.put(id, getNote(id).withText(text));
    }

    public synchronized List<Note> getNotes() {
        return List.copyOf(notes.values());
    }

    private Note getNote(NoteId id) {
        Note note = notes.get(id);
        if (note == null) {
            throw new UnknownNoteException(id);
        }
        return note;
    }
}
