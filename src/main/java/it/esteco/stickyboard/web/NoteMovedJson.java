package it.esteco.stickyboard.web;

import com.fasterxml.jackson.annotation.JsonTypeName;
import it.esteco.stickyboard.NoteMoved;

@JsonTypeName("noteMoved")
public record NoteMovedJson(String id, PositionJson from, PositionJson to) implements ChangeJson {

    public static NoteMovedJson from(NoteMoved moved) {
        return new NoteMovedJson(moved.id().value(), PositionJson.from(moved.from()), PositionJson.from(moved.to()));
    }
}
