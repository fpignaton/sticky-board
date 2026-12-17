package it.esteco.stickyboard.web;

import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import io.javalin.http.staticfiles.Location;
import it.esteco.stickyboard.Board;
import it.esteco.stickyboard.DuplicateNoteException;
import it.esteco.stickyboard.NoteId;
import it.esteco.stickyboard.UnknownNoteException;

public class BoardServer {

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
        app.post("/api/undo", this::undo);
        app.exception(UnknownNoteException.class, (exception, ctx) -> ctx.status(HttpStatus.NOT_FOUND));
        app.exception(DuplicateNoteException.class, (exception, ctx) -> ctx.status(HttpStatus.CONFLICT));
        return app;
    }

    private void getNotes(Context ctx) {
        ctx.json(board.getNotes().stream().map(NoteJson::from).toList());
    }

    private void addNote(Context ctx) {
        board.add(ctx.bodyValidator(NoteJson.class).get().toNote());
        ctx.status(HttpStatus.CREATED);
    }

    private void removeNote(Context ctx) {
        board.remove(getNoteId(ctx));
    }

    private void moveNote(Context ctx) {
        board.move(getNoteId(ctx), ctx.bodyValidator(PositionJson.class).get().toPosition());
    }

    private void editNoteText(Context ctx) {
        board.editText(getNoteId(ctx), ctx.bodyValidator(TextJson.class).get().text());
    }

    private void undo(Context ctx) {
        board.undo()
                .map(NoteRemovedJson::from)
                .ifPresentOrElse(ctx::json, () -> ctx.status(HttpStatus.NO_CONTENT));
    }

    private NoteId getNoteId(Context ctx) {
        return new NoteId(ctx.pathParam("id"));
    }
}
