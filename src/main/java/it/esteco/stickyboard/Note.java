package it.esteco.stickyboard;

public record Note(NoteId id, Position position, String text) {

    public Note moveTo(Position newPosition) {
        return new Note(id, newPosition, text);
    }

    public Note withText(String newText) {
        return new Note(id, position, newText);
    }
}
