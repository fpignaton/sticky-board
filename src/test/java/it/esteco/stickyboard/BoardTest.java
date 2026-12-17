package it.esteco.stickyboard;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BoardTest {

    private static final NoteId ID = new NoteId("note-1");
    private static final Note NOTE = new Note(ID, new Position(10, 20), "buy milk");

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
        Note second = new Note(new NoteId("note-2"), new Position(0, 0), "");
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

        assertEquals(List.of(new Note(ID, new Position(300, 40), "buy milk")), board.getNotes());
    }

    @Test
    void editingANoteChangesOnlyItsText() {
        board.add(NOTE);

        board.editText(ID, "buy bread");

        assertEquals(List.of(new Note(ID, new Position(10, 20), "buy bread")), board.getNotes());
    }

    @Test
    void aRemovedNoteIsNoLongerOnTheBoard() {
        board.add(NOTE);

        board.remove(ID);

        assertEquals(List.of(), board.getNotes());
    }

    @Test
    void undoingAnAddedNoteTakesItOffTheBoard() {
        board.add(NOTE);

        board.undo();

        assertEquals(List.of(), board.getNotes());
    }

    @Test
    void undoingAnAddedNoteAnswersThatItWasRemoved() {
        board.add(NOTE);

        assertEquals(Optional.of(new NoteRemoved(NOTE, 0)), board.undo());
    }

    @Test
    void undoingARemovedNoteBringsItBackInItsPlace() {
        Note second = new Note(new NoteId("note-2"), new Position(0, 0), "");
        Note third = new Note(new NoteId("note-3"), new Position(0, 0), "");
        board.add(NOTE);
        board.add(second);
        board.add(third);
        board.remove(second.id());

        board.undo();

        assertEquals(List.of(NOTE, second, third), board.getNotes());
    }

    @Test
    void undoingARemovedNoteAnswersThatItWasAdded() {
        board.add(NOTE);
        board.remove(ID);

        assertEquals(Optional.of(new NoteAdded(NOTE, 0)), board.undo());
    }

    @Test
    void undoingAMovedNoteBringsItBackToWhereItWas() {
        board.add(NOTE);
        board.move(ID, new Position(300, 40));

        board.undo();

        assertEquals(List.of(NOTE), board.getNotes());
    }

    @Test
    void undoingAMovedNoteAnswersThatItWasMovedBack() {
        board.add(NOTE);
        board.move(ID, new Position(300, 40));

        assertEquals(Optional.of(new NoteMoved(ID, new Position(300, 40), new Position(10, 20))), board.undo());
    }

    @Test
    void undoingAnEditedTextBringsBackThePreviousText() {
        board.add(NOTE);
        board.editText(ID, "buy bread");

        board.undo();

        assertEquals(List.of(NOTE), board.getNotes());
    }

    @Test
    void undoingAnEditedTextAnswersThatItWasEditedBack() {
        board.add(NOTE);
        board.editText(ID, "buy bread");

        assertEquals(Optional.of(new NoteTextEdited(ID, "buy bread", "buy milk")), board.undo());
    }

    @Test
    void undoWithNothingLeftDoesNothing() {
        board.undo();

        assertEquals(List.of(), board.getNotes());
    }

    @Test
    void changingANoteThatIsNotOnTheBoardIsRefused() {
        assertThrows(UnknownNoteException.class, () -> board.move(ID, new Position(0, 0)));
        assertThrows(UnknownNoteException.class, () -> board.editText(ID, "anything"));
        assertThrows(UnknownNoteException.class, () -> board.remove(ID));
    }
}
