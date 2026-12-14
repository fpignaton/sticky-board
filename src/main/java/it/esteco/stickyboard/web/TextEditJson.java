package it.esteco.stickyboard.web;

import java.util.Objects;

public record TextEditJson(int baseVersion, String value) {

    public TextEditJson {
        Objects.requireNonNull(value);
    }
}
