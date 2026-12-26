package com.equivalentaccess.shared.codex;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link CodexTheme}. */
class CodexThemeTest {
    /** Reads the text as a theme file. */
    private static CodexTheme read(String json) {
        return CodexTheme.fromJson(JsonParser.parseString(json).getAsJsonObject());
    }

    /** Cases for {@code fromJson()}. */
    @Nested
    @DisplayName("Method fromJson() behaves correctly")
    class FromJson {
        /** An empty theme keeps every built-in colour. */
        @Test
        void fromJsonOfNothingIsTheDefault() {
            assertEquals(CodexTheme.DEFAULT, read("{}"));
        }

        /** A colour may carry its own alpha or be opaque. */
        @Test
        void fromJsonReadsColoursWithAndWithoutAlpha() {
            assertEquals(0xFF102030, read("{\"title\":\"#102030\"}").title());
            assertEquals(0x40102030, read("{\"text\":\"#40102030\"}").text());
        }

        /** A wrong colour keeps the built-in one. */
        @Test
        void fromJsonKeepsTheDefaultForAWrongColour() {
            assertEquals(
                    CodexTheme.DEFAULT, read("{\"title\":\"red\",\"text\":\"#12\",\"muted\":[]}"));
        }
    }
}
