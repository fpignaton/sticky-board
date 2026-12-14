package it.esteco.stickyboard;

import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NoteTest {

    private static final NoteId ID = new NoteId("note-1");
    private static final Note NOTE = Note.create(ID, new Position(10, 20), "buy milk");

    @Test
    void aNewNoteStartsAtVersionZeroForPositionAndText() {
        assertEquals(new Note(ID, new Versioned<>(new Position(10, 20), 0), new Versioned<>("buy milk", 0)), NOTE);
    }

    @Test
    void aMoveBasedOnTheCurrentPositionChangesOnlyThePosition() {
        Optional<Note> moved = NOTE.moveTo(0, new Position(300, 40));

        assertEquals(Optional.of(new Note(ID, new Versioned<>(new Position(300, 40), 1), Versioned.initial("buy milk"))), moved);
    }

    @Test
    void aMoveBasedOnAnOldPositionIsRejected() {
        Note moved = NOTE.moveTo(0, new Position(300, 40)).orElseThrow();

        assertEquals(Optional.empty(), moved.moveTo(0, new Position(1, 1)));
    }

    @Test
    void aTextEditBasedOnTheCurrentTextChangesOnlyTheText() {
        Optional<Note> edited = NOTE.withText(0, "buy bread");

        assertEquals(Optional.of(new Note(ID, Versioned.initial(new Position(10, 20)), new Versioned<>("buy bread", 1))), edited);
    }

    @Test
    void aTextEditBasedOnAnOldTextIsRejected() {
        Note edited = NOTE.withText(0, "buy bread").orElseThrow();

        assertEquals(Optional.empty(), edited.withText(0, "buy eggs"));
    }

    @Property
    void aMoveAndATextEditGiveTheSameNoteInEitherOrder(@ForAll double x, @ForAll double y, @ForAll String text) {
        Position position = new Position(x, y);

        Optional<Note> movedThenEdited = NOTE.moveTo(0, position).flatMap(moved -> moved.withText(0, text));
        Optional<Note> editedThenMoved = NOTE.withText(0, text).flatMap(edited -> edited.moveTo(0, position));

        assertTrue(movedThenEdited.isPresent());
        assertEquals(movedThenEdited, editedThenMoved);
    }
}
