package it.esteco.stickyboard.web;

import it.esteco.stickyboard.Position;

public record PositionJson(double x, double y) {

    public static PositionJson from(Position position) {
        return new PositionJson(position.x(), position.y());
    }

    public Position toPosition() {
        return new Position(x, y);
    }
}
