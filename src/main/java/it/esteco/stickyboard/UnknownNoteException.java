package it.esteco.stickyboard;

public class UnknownNoteException extends RuntimeException {

    public UnknownNoteException(NoteId id) {
        super("There is no note " + id.value());
    }
}
