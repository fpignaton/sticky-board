package it.esteco.stickyboard.web;

import it.esteco.stickyboard.NoteRemoved;

public record NoteRemovedJson(String id) {

    public static NoteRemovedJson from(NoteRemoved removed) {
        return new NoteRemovedJson(removed.id().value());
    }
}
