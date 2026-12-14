package it.esteco.stickyboard.web;

import java.util.Objects;

public record PositionEditJson(int baseVersion, PositionJson value) {

    public PositionEditJson {
        Objects.requireNonNull(value);
    }
}
