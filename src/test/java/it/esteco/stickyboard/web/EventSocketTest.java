package it.esteco.stickyboard.web;

import io.javalin.Javalin;
import io.javalin.testtools.JavalinTest;
import it.esteco.stickyboard.Board;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EventSocketTest {

    private static final NewNoteJson NOTE = new NewNoteJson("note-1", new PositionJson(10, 20), "buy milk");

    private final Javalin app = new BoardServer(new Board()).createApp();

    @Test
    void aConnectionFirstReceivesTheNotesAlreadyOnTheBoard() {
        JavalinTest.test(app, (server, client) -> {
            client.post("/api/notes", NOTE);

            BlockingQueue<String> received = connect(server.port());

            assertEquals(
                    "{\"type\":\"noteChanged\",\"note\":{\"id\":\"note-1\","
                            + "\"position\":{\"value\":{\"x\":10.0,\"y\":20.0},\"version\":0},"
                            + "\"text\":{\"value\":\"buy milk\",\"version\":0}}}",
                    received.poll(5, TimeUnit.SECONDS));
        });
    }

    @Test
    void aConnectionReceivesEveryChangeMadeAfterItOpened() {
        JavalinTest.test(app, (server, client) -> {
            client.post("/api/notes", NOTE);
            BlockingQueue<String> received = connect(server.port());
            received.poll(5, TimeUnit.SECONDS);

            client.put("/api/notes/note-1/text", new TextEditJson(0, "buy bread"));
            client.delete("/api/notes/note-1");

            assertEquals(
                    "{\"type\":\"noteChanged\",\"note\":{\"id\":\"note-1\","
                            + "\"position\":{\"value\":{\"x\":10.0,\"y\":20.0},\"version\":0},"
                            + "\"text\":{\"value\":\"buy bread\",\"version\":1}}}",
                    received.poll(5, TimeUnit.SECONDS));
            assertEquals("{\"type\":\"noteRemoved\",\"id\":\"note-1\"}", received.poll(5, TimeUnit.SECONDS));
        });
    }

    private BlockingQueue<String> connect(int port) {
        BlockingQueue<String> received = new LinkedBlockingQueue<>();
        HttpClient.newHttpClient().newWebSocketBuilder()
                .buildAsync(URI.create("ws://localhost:" + port + "/api/events"), new WebSocket.Listener() {
                    @Override
                    public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
                        received.add(data.toString());
                        webSocket.request(1);
                        return null;
                    }
                })
                .join();
        return received;
    }
}
