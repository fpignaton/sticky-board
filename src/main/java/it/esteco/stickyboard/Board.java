package it.esteco.stickyboard;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class Board {

    private final Map<NoteId, Note> notes = new LinkedHashMap<>();
    private final Deque<Change> changes = new ArrayDeque<>();

    public synchronized void add(Note note) {
        if (notes.containsKey(note.id())) {
            throw new DuplicateNoteException(note.id());
        }
        changes.push(new NoteAdded(note, notes.size()));
        notes.put(note.id(), note);
    }

    public synchronized void remove(NoteId id) {
        int index = List.copyOf(notes.keySet()).indexOf(id);
        Note note = notes.remove(id);
        if (note == null) {
            throw new UnknownNoteException(id);
        }
        changes.push(new NoteRemoved(note, index));
    }

    public synchronized void move(NoteId id, Position position) {
        Note note = getNote(id);
        notes.put(id, note.moveTo(position));
        changes.push(new NoteMoved(id, note.position(), position));
    }

    public synchronized void editText(NoteId id, String text) {
        Note note = getNote(id);
        notes.put(id, note.withText(text));
        changes.push(new NoteTextEdited(id, note.text(), text));
    }

    public synchronized Optional<Change> undo() {
        if (changes.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(changes.pop().undo(notes));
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
