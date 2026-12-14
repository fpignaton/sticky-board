package it.esteco.stickyboard.web;

import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import io.javalin.http.staticfiles.Location;
import it.esteco.stickyboard.Board;
import it.esteco.stickyboard.ChangeOutcome;
import it.esteco.stickyboard.DuplicateNoteException;
import it.esteco.stickyboard.NoteId;

import java.util.Map;

public class BoardServer {

    private static final Map<ChangeOutcome, HttpStatus> STATUS_BY_OUTCOME = Map.of(
            ChangeOutcome.ACCEPTED, HttpStatus.OK,
            ChangeOutcome.REJECTED, HttpStatus.CONFLICT,
            ChangeOutcome.NOTE_GONE, HttpStatus.NOT_FOUND);

    private final Board board;

    public BoardServer(Board board) {
        this.board = board;
    }

    public Javalin createApp() {
        Javalin app = Javalin.create(config -> config.staticFiles.add("/public", Location.CLASSPATH));
        app.get("/api/notes", this::getNotes);
        app.post("/api/notes", this::addNote);
        app.delete("/api/notes/{id}", this::removeNote);
        app.put("/api/notes/{id}/position", this::moveNote);
        app.put("/api/notes/{id}/text", this::editNoteText);
        app.ws("/api/events", new EventSocket(board)::configure);
        app.exception(DuplicateNoteException.class, (exception, ctx) -> ctx.status(HttpStatus.CONFLICT));
        return app;
    }

    private void getNotes(Context ctx) {
        ctx.json(board.getNotes().stream().map(NoteJson::from).toList());
    }

    private void addNote(Context ctx) {
        board.add(ctx.bodyValidator(NewNoteJson.class).get().toNote());
        ctx.status(HttpStatus.CREATED);
    }

    private void removeNote(Context ctx) {
        board.remove(getNoteId(ctx));
    }

    private void moveNote(Context ctx) {
        PositionEditJson edit = ctx.bodyValidator(PositionEditJson.class).get();
        ctx.status(STATUS_BY_OUTCOME.get(board.move(getNoteId(ctx), edit.baseVersion(), edit.value().toPosition())));
    }

    private void editNoteText(Context ctx) {
        TextEditJson edit = ctx.bodyValidator(TextEditJson.class).get();
        ctx.status(STATUS_BY_OUTCOME.get(board.editText(getNoteId(ctx), edit.baseVersion(), edit.value())));
    }

    private NoteId getNoteId(Context ctx) {
        return new NoteId(ctx.pathParam("id"));
    }
}
