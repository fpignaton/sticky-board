package it.esteco.stickyboard;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class VersionedTest {

    @Test
    void anInitialValueHasVersionZero() {
        assertEquals(new Versioned<>("buy milk", 0), Versioned.initial("buy milk"));
    }

    @Test
    void anUpdateBasedOnTheCurrentVersionIsAcceptedAndRaisesTheVersion() {
        Versioned<String> text = Versioned.initial("buy milk");

        assertEquals(Optional.of(new Versioned<>("buy bread", 1)), text.update(0, "buy bread"));
    }

    @Test
    void anUpdateBasedOnAnOlderVersionIsRejected() {
        Versioned<String> text = new Versioned<>("buy bread", 1);

        assertEquals(Optional.empty(), text.update(0, "buy eggs"));
    }

    @Test
    void anUpdateBasedOnAVersionThatDoesNotExistYetIsRejected() {
        Versioned<String> text = Versioned.initial("buy milk");

        assertEquals(Optional.empty(), text.update(1, "buy eggs"));
    }
}
