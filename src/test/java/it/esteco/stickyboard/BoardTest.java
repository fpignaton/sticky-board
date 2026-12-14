package it.esteco.stickyboard;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BoardTest {

    private static final NoteId ID = new NoteId("note-1");
    private static final Note NOTE = Note.create(ID, new Position(10, 20), "buy milk");

    private final Board board = new Board();

    @Test
    void aNewBoardHasNoNotes() {
        assertEquals(List.of(), board.getNotes());
    }

    @Test
    void anAddedNoteIsOnTheBoard() {
        board.add(NOTE);

        assertEquals(List.of(NOTE), board.getNotes());
    }

    @Test
    void notesKeepTheOrderTheyWereAddedIn() {
        Note second = Note.create(new NoteId("note-2"), new Position(0, 0), "");
        board.add(NOTE);
        board.add(second);

        assertEquals(List.of(NOTE, second), board.getNotes());
    }

    @Test
    void addingTheSameNoteTwiceIsRefused() {
        board.add(NOTE);

        assertThrows(DuplicateNoteException.class, () -> board.add(NOTE));
    }

    @Test
    void movingANoteChangesOnlyItsPosition() {
        board.add(NOTE);

        board.move(ID, new Position(300, 40));

        assertEquals(List.of(new Note(ID, new Versioned<>(new Position(300, 40), 1), Versioned.initial("buy milk"))), board.getNotes());
    }

    @Test
    void editingANoteChangesOnlyItsText() {
        board.add(NOTE);

        board.editText(ID, "buy bread");

        assertEquals(List.of(new Note(ID, Versioned.initial(new Position(10, 20)), new Versioned<>("buy bread", 1))), board.getNotes());
    }

    @Test
    void aRemovedNoteIsNoLongerOnTheBoard() {
        board.add(NOTE);

        board.remove(ID);

        assertEquals(List.of(), board.getNotes());
    }

    @Test
    void changingANoteThatIsNotOnTheBoardIsRefused() {
        assertThrows(UnknownNoteException.class, () -> board.move(ID, new Position(0, 0)));
        assertThrows(UnknownNoteException.class, () -> board.editText(ID, "anything"));
        assertThrows(UnknownNoteException.class, () -> board.remove(ID));
    }
}
