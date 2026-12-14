package it.esteco.stickyboard.web;

import io.javalin.websocket.WsConfig;
import io.javalin.websocket.WsConnectContext;
import io.javalin.websocket.WsContext;
import it.esteco.stickyboard.Board;
import it.esteco.stickyboard.BoardEvent;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public class EventSocket {

    private final Board board;
    private final Map<String, Consumer<BoardEvent>> subscribers = new ConcurrentHashMap<>();

    public EventSocket(Board board) {
        this.board = board;
    }

    public void configure(WsConfig ws) {
        ws.onConnect(this::subscribe);
        ws.onClose(ctx -> board.unsubscribe(subscribers.remove(ctx.sessionId())));
    }

    private void subscribe(WsConnectContext ctx) {
        ctx.enableAutomaticPings();
        Consumer<BoardEvent> subscriber = event -> send(ctx, event);
        subscribers.put(ctx.sessionId(), subscriber);
        board.subscribe(subscriber);
    }

    private void send(WsContext ctx, BoardEvent event) {
        if (ctx.session.isOpen()) {
            ctx.send(EventJson.from(event));
        }
    }
}
