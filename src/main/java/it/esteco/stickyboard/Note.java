package it.esteco.stickyboard;

import java.util.Optional;

public record Note(NoteId id, Versioned<Position> position, Versioned<String> text) {

    public static Note create(NoteId id, Position position, String text) {
        return new Note(id, Versioned.initial(position), Versioned.initial(text));
    }

    public Optional<Note> moveTo(int baseVersion, Position newPosition) {
        return position.update(baseVersion, newPosition).map(moved -> new Note(id, moved, text));
    }

    public Optional<Note> withText(int baseVersion, String newText) {
        return text.update(baseVersion, newText).map(edited -> new Note(id, position, edited));
    }
}
