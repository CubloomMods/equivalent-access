package com.equivalentaccess.shared.chat.domain.services;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.regex.Pattern;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link ChatFilterService}. */
class ChatFilterServiceTest {
    /** One good pattern and one broken one. */
    private final ChatFilterService filter =
            new ChatFilterService(List.of(Pattern.compile("spell")), List.of("["));

    /** Cases for {@code hides()}. */
    @Nested
    @DisplayName("Method hides() behaves correctly")
    class HidesCalls {
        /** A pattern is searched anywhere in the line, not matched against all of it. */
        @Test
        void hidesFindsAPatternInsideALine() {
            assertTrue(filter.hides("Learned spell: x"));
        }

        /** Lines no pattern finds stay visible. */
        @Test
        void hidesLeavesOtherLinesAlone() {
            assertFalse(filter.hides("Hello"));
        }
    }
}
