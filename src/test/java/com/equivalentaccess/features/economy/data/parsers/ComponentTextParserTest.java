package com.equivalentaccess.features.economy.data.parsers;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonParser;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link ComponentTextParser}. */
class ComponentTextParserTest {
    /** The text at the field of the written component. */
    private static Optional<String> text(String json, String field) {
        return ComponentTextParser.text(JsonParser.parseString(json), Optional.ofNullable(field));
    }

    /** Cases for {@code text()}. */
    @Nested
    @DisplayName("Method text() behaves correctly")
    class Text {
        /** A component that is one value is read as text. */
        @Test
        void textReadsTheComponentItself() {
            assertEquals(Optional.of("a:b"), text("'a:b'", null));
            assertEquals(Optional.of("3"), text("3", null));
        }

        /** A field is followed step by step. */
        @Test
        void textFollowsADottedField() {
            assertEquals(Optional.of("a:b"), text("{'potion':'a:b'}", "potion"));
            assertEquals(Optional.of("4"), text("{'a':{'b':4}}", "a.b"));
        }

        /** What is missing, or is not one value, reads as nothing. */
        @Test
        void textOfNothingOrAGroupIsEmpty() {
            assertEquals(Optional.empty(), text("{'a':1}", "b"));
            assertEquals(Optional.empty(), text("3", "b"));
            assertEquals(Optional.empty(), text("{'a':1}", null));
            assertEquals(Optional.empty(), text("[1]", null));
        }
    }
}
