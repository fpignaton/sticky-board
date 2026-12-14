package it.esteco.stickyboard.web;

import it.esteco.stickyboard.Versioned;

import java.util.function.Function;

public record VersionedJson<J>(J value, int version) {

    public static <T, J> VersionedJson<J> from(Versioned<T> versioned, Function<T, J> toJson) {
        return new VersionedJson<>(toJson.apply(versioned.value()), versioned.version());
    }
}
