package it.esteco.stickyboard.web;

import io.javalin.Javalin;
import io.javalin.testtools.JavalinTest;
import it.esteco.stickyboard.Board;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BoardServerTest {

    private static final NewNoteJson NOTE = new NewNoteJson("note-1", new PositionJson(10, 20), "buy milk");

    private final Javalin app = new BoardServer(new Board()).createApp();

    @Test
    void anAddedNoteIsReturnedAtVersionZero() {
        JavalinTest.test(app, (server, client) -> {
            assertEquals(201, client.post("/api/notes", NOTE).code());

            assertEquals(
                    "[{\"id\":\"note-1\","
                            + "\"position\":{\"value\":{\"x\":10.0,\"y\":20.0},\"version\":0},"
                            + "\"text\":{\"value\":\"buy milk\",\"version\":0}}]",
                    client.get("/api/notes").body().string());
        });
    }

    @Test
    void aMovedAndEditedNoteIsReturnedWithItsNewPositionAndText() {
        JavalinTest.test(app, (server, client) -> {
            client.post("/api/notes", NOTE);

            assertEquals(200, client.put("/api/notes/note-1/position", new PositionEditJson(0, new PositionJson(300, 40))).code());
            assertEquals(200, client.put("/api/notes/note-1/text", new TextEditJson(0, "buy bread")).code());

            assertEquals(
                    "[{\"id\":\"note-1\","
                            + "\"position\":{\"value\":{\"x\":300.0,\"y\":40.0},\"version\":1},"
                            + "\"text\":{\"value\":\"buy bread\",\"version\":1}}]",
                    client.get("/api/notes").body().string());
        });
    }

    @Test
    void theSecondOfTwoChangesBasedOnTheSameVersionIsAConflict() {
        JavalinTest.test(app, (server, client) -> {
            client.post("/api/notes", NOTE);
            client.put("/api/notes/note-1/text", new TextEditJson(0, "buy bread"));

            assertEquals(409, client.put("/api/notes/note-1/text", new TextEditJson(0, "buy eggs")).code());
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
    void aChangeToARemovedNoteIsNotFound() {
        JavalinTest.test(app, (server, client) -> {
            client.post("/api/notes", NOTE);
            client.delete("/api/notes/note-1");

            assertEquals(404, client.put("/api/notes/note-1/text", new TextEditJson(0, "anything")).code());
        });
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
