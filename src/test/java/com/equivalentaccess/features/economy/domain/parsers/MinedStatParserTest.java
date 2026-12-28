package com.equivalentaccess.features.economy.domain.parsers;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link MinedStatParser}. */
class MinedStatParserTest {
    @Nested
    @DisplayName("Method target() behaves correctly")
    class Target {
        @Test
        void targetReadsABlockOrATagAndNothingElse() {
            assertEquals(
                    Optional.of("minecraft:iron_ore"),
                    MinedStatParser.target("mined:minecraft:iron_ore"));
            assertEquals(
                    Optional.of("#minecraft:logs"),
                    MinedStatParser.target("mined:#minecraft:logs"));
            assertEquals(Optional.empty(), MinedStatParser.target("mined:"));
            assertEquals(Optional.empty(), MinedStatParser.target("killed"));
        }
    }

    @Nested
    @DisplayName("Method name() behaves correctly")
    class Name {
        @Test
        void nameWritesTheBlockOrTagInWords() {
            assertEquals("Iron Ore", MinedStatParser.name("minecraft:iron_ore"));
            assertEquals("Logs", MinedStatParser.name("#minecraft:logs"));
        }
    }
}
