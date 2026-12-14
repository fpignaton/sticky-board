package it.esteco.stickyboard;

import java.util.Optional;

public record Versioned<T>(T value, int version) {

    public static <T> Versioned<T> initial(T value) {
        return new Versioned<>(value, 0);
    }

    public Optional<Versioned<T>> update(int baseVersion, T newValue) {
        return baseVersion == version ? Optional.of(new Versioned<>(newValue, version + 1)) : Optional.empty();
    }
}
