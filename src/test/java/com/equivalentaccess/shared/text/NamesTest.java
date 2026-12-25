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

    /** Cases for {@code lastSegment()}. */
    @Nested
    @DisplayName("Method lastSegment() behaves correctly")
    class LastSegmentCalls {
        /** Compass messages name the structure, not its namespace or folder. */
        @Test
        void lastSegmentNamesOnlyTheEndOfATag() {
            assertEquals("Plains", Names.lastSegment("#minecraft:village/plains"));
        }
    }
}
