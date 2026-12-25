package com.equivalentaccess.features.shop.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link Placeholders}. */
class PlaceholdersTest {

    /** Cases for {@code fill()}. */
    @Nested
    @DisplayName("Method fill() behaves correctly")
    class FillCalls {
        /** Placeholders in commands are filled with the player name. */
        @Test
        void fillPutsThePlayerNameIntoTheCommand() {
            assertEquals(
                    "execute as Steve run x",
                    Placeholders.fill("execute as %player% run x", "Steve"));
        }
    }
}
