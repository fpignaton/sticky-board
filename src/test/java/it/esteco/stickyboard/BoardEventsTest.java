package it.esteco.stickyboard;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BoardEventsTest {

    private static final NoteId ID = new NoteId("note-1");
    private static final Note NOTE = Note.create(ID, new Position(10, 20), "buy milk");

    private final Board board = new Board();
    private final List<BoardEvent> received = new ArrayList<>();

    @Test
    void aNewSubscriberFirstReceivesTheNotesAlreadyOnTheBoard() {
        board.add(NOTE);

        board.subscribe(received::add);

        assertEquals(List.of(new BoardEvent.NoteChanged(NOTE)), received);
    }

    @Test
    void anAddedNoteIsPublished() {
        board.subscribe(received::add);

        board.add(NOTE);

        assertEquals(List.of(new BoardEvent.NoteChanged(NOTE)), received);
    }

    @Test
    void anAcceptedChangeIsPublishedWithTheNoteAsItIsNow() {
        board.add(NOTE);
        board.subscribe(received::add);
        received.clear();

        board.editText(ID, 0, "buy bread");

        Note edited = new Note(ID, Versioned.initial(new Position(10, 20)), new Versioned<>("buy bread", 1));
        assertEquals(List.of(new BoardEvent.NoteChanged(edited)), received);
    }

    @Test
    void aRejectedChangeIsNotPublished() {
        board.add(NOTE);
        board.move(ID, 0, new Position(300, 40));
        board.subscribe(received::add);
        received.clear();

        board.move(ID, 0, new Position(1, 1));

        assertEquals(List.of(), received);
    }

    @Test
    void aRemovedNoteIsPublishedOnce() {
        board.add(NOTE);
        board.subscribe(received::add);
        received.clear();

        board.remove(ID);
        board.remove(ID);

        assertEquals(List.of(new BoardEvent.NoteRemoved(ID)), received);
    }

    @Test
    void anUnsubscribedSubscriberReceivesNothingMore() {
        Consumer<BoardEvent> subscriber = received::add;
        board.subscribe(subscriber);
        board.unsubscribe(subscriber);

        board.add(NOTE);

        assertEquals(List.of(), received);
    }
}
