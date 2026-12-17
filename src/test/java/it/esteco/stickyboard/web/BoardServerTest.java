package it.esteco.stickyboard.web;

import io.javalin.Javalin;
import io.javalin.testtools.JavalinTest;
import it.esteco.stickyboard.Board;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BoardServerTest {

    private static final NoteJson NOTE = new NoteJson("note-1", new PositionJson(10, 20), "buy milk");

    private final Javalin app = new BoardServer(new Board()).createApp();

    @Test
    void anAddedNoteIsReturned() {
        JavalinTest.test(app, (server, client) -> {
            assertEquals(201, client.post("/api/notes", NOTE).code());

            assertEquals(
                    "[{\"id\":\"note-1\",\"position\":{\"x\":10.0,\"y\":20.0},\"text\":\"buy milk\"}]",
                    client.get("/api/notes").body().string());
        });
    }

    @Test
    void aMovedAndEditedNoteIsReturnedWithItsNewPositionAndText() {
        JavalinTest.test(app, (server, client) -> {
            client.post("/api/notes", NOTE);

            assertEquals(200, client.put("/api/notes/note-1/position", new PositionJson(300, 40)).code());
            assertEquals(200, client.put("/api/notes/note-1/text", new TextJson("buy bread")).code());

            assertEquals(
                    "[{\"id\":\"note-1\",\"position\":{\"x\":300.0,\"y\":40.0},\"text\":\"buy bread\"}]",
                    client.get("/api/notes").body().string());
        });
    }

    @Test
    void aRemovedNoteIsNotReturned() {
        JavalinTest.test(app, (server, client) -> {
            client.post("/api/notes", NOTE);

            assertEquals(200, client.delete("/api/notes/note-1").code());

            assertEquals("[]", client.get("/api/notes").body().string());
        });
    }

    @Test
    void undoingAnAddedNoteAnswersThatItWasRemoved() {
        JavalinTest.test(app, (server, client) -> {
            client.post("/api/notes", NOTE);

            assertEquals(
                    "{\"type\":\"noteRemoved\",\"note\":{\"id\":\"note-1\",\"position\":{\"x\":10.0,\"y\":20.0},\"text\":\"buy milk\"},\"index\":0}",
                    client.post("/api/undo").body().string());
        });
    }

    @Test
    void undoingARemovedNoteAnswersThatItWasAdded() {
        JavalinTest.test(app, (server, client) -> {
            client.post("/api/notes", NOTE);
            client.delete("/api/notes/note-1");

            assertEquals(
                    "{\"type\":\"noteAdded\",\"note\":{\"id\":\"note-1\",\"position\":{\"x\":10.0,\"y\":20.0},\"text\":\"buy milk\"},\"index\":0}",
                    client.post("/api/undo").body().string());
        });
    }

    @Test
    void undoingAMovedNoteAnswersThatItWasMovedBack() {
        JavalinTest.test(app, (server, client) -> {
            client.post("/api/notes", NOTE);
            client.put("/api/notes/note-1/position", new PositionJson(300, 40));

            assertEquals(
                    "{\"type\":\"noteMoved\",\"id\":\"note-1\",\"from\":{\"x\":300.0,\"y\":40.0},\"to\":{\"x\":10.0,\"y\":20.0}}",
                    client.post("/api/undo").body().string());
        });
    }

    @Test
    void undoingAnEditedTextAnswersThatItWasEditedBack() {
        JavalinTest.test(app, (server, client) -> {
            client.post("/api/notes", NOTE);
            client.put("/api/notes/note-1/text", new TextJson("buy bread"));

            assertEquals(
                    "{\"type\":\"noteTextEdited\",\"id\":\"note-1\",\"from\":\"buy bread\",\"to\":\"buy milk\"}",
                    client.post("/api/undo").body().string());
        });
    }

    @Test
    void undoWithNothingLeftAnswersNoContent() {
        JavalinTest.test(app, (server, client) ->
                assertEquals(204, client.post("/api/undo").code()));
    }

    @Test
    void aNoteThatIsNotOnTheBoardIsNotFound() {
        JavalinTest.test(app, (server, client) ->
                assertEquals(404, client.put("/api/notes/missing/text", new TextJson("anything")).code()));
    }

    @Test
    void addingTheSameNoteTwiceIsAConflict() {
        JavalinTest.test(app, (server, client) -> {
            client.post("/api/notes", NOTE);

            assertEquals(409, client.post("/api/notes", NOTE).code());
        });
    }

    @Test
    void aNoteWithoutTextIsABadRequest() {
        JavalinTest.test(app, (server, client) ->
                assertEquals(400, client.post("/api/notes", "{\"id\":\"note-1\",\"position\":{\"x\":1,\"y\":2}}").code()));
    }
}
