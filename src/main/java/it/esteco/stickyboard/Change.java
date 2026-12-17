package it.esteco.stickyboard;

import java.util.Map;

public sealed interface Change permits NoteAdded, NoteRemoved, NoteMoved, NoteTextEdited {

    Change undo(Map<NoteId, Note> notes);
}
