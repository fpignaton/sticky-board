package it.esteco.stickyboard;

public sealed interface BoardEvent {

    record NoteChanged(Note note) implements BoardEvent {
    }

    record NoteRemoved(NoteId id) implements BoardEvent {
    }
}
