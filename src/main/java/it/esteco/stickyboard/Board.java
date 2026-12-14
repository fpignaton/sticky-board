package it.esteco.stickyboard;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

public class Board {

    private final Map<NoteId, Note> notes = new LinkedHashMap<>();
    private final List<Consumer<BoardEvent>> subscribers = new ArrayList<>();

    public synchronized void subscribe(Consumer<BoardEvent> subscriber) {
        notes.values().forEach(note -> subscriber.accept(new BoardEvent.NoteChanged(note)));
        subscribers.add(subscriber);
    }

    public synchronized void unsubscribe(Consumer<BoardEvent> subscriber) {
        subscribers.remove(subscriber);
    }

    public synchronized void add(Note note) {
        if (notes.containsKey(note.id())) {
            throw new DuplicateNoteException(note.id());
        }
        notes.put(note.id(), note);
        publish(new BoardEvent.NoteChanged(note));
    }

    public synchronized void remove(NoteId id) {
        if (notes.remove(id) != null) {
            publish(new BoardEvent.NoteRemoved(id));
        }
    }

    public synchronized void move(NoteId id, Position position) {
        move(id, getNote(id).position().version(), position);
    }

    public synchronized ChangeOutcome move(NoteId id, int baseVersion, Position position) {
        return change(id, note -> note.moveTo(baseVersion, position));
    }

    public synchronized void editText(NoteId id, String text) {
        editText(id, getNote(id).text().version(), text);
    }

    public synchronized ChangeOutcome editText(NoteId id, int baseVersion, String text) {
        return change(id, note -> note.withText(baseVersion, text));
    }

    public synchronized List<Note> getNotes() {
        return List.copyOf(notes.values());
    }

    private ChangeOutcome change(NoteId id, Function<Note, Optional<Note>> change) {
        Note note = notes.get(id);
        if (note == null) {
            return ChangeOutcome.NOTE_GONE;
        }
        Optional<Note> changed = change.apply(note);
        changed.ifPresent(changedNote -> {
            notes.put(id, changedNote);
            publish(new BoardEvent.NoteChanged(changedNote));
        });
        return changed.isPresent() ? ChangeOutcome.ACCEPTED : ChangeOutcome.REJECTED;
    }

    private void publish(BoardEvent event) {
        subscribers.forEach(subscriber -> subscriber.accept(event));
    }

    private Note getNote(NoteId id) {
        Note note = notes.get(id);
        if (note == null) {
            throw new UnknownNoteException(id);
        }
        return note;
    }
}
