package it.esteco.stickyboard;

public class DuplicateNoteException extends RuntimeException {

    public DuplicateNoteException(NoteId id) {
        super("There is already a note " + id.value());
    }
}
