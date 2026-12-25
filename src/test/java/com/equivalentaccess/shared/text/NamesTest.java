package com.equivalentaccess.shared.text;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class NamesTest {
    @Nested
    @DisplayName("Method capitalized() behaves correctly")
    class Capitalized {
        @Test
        void capitalizedSpacesUnderscoresAndCapitalizesTheFirstLetter() {
            assertEquals("Ancient city", Names.capitalized("ancient_city"));
        }

        @Test
        void capitalizedLeavesAnEmptyNameEmpty() {
            assertEquals("", Names.capitalized(""));
        }
    }
}
