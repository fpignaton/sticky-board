package it.esteco.stickyboard.web;

import java.util.Objects;

public record TextJson(String text) {

    public TextJson {
        Objects.requireNonNull(text);
    }
}
