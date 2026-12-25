package com.equivalentaccess.shared.text;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link Names}. */
class NamesTest {
    /** Cases for {@code capitalized()}. */
    @Nested
    @DisplayName("Method capitalized() behaves correctly")
    class Capitalized {
        /** Ids are shown to players as words. */
        @Test
        void capitalizedSpacesUnderscoresAndCapitalizesTheFirstLetter() {
            assertEquals("Ancient city", Names.capitalized("ancient_city"));
        }

        /** An empty id must not throw. */
        @Test
        void capitalizedLeavesAnEmptyNameEmpty() {
            assertEquals("", Names.capitalized(""));
        }
    }
}
