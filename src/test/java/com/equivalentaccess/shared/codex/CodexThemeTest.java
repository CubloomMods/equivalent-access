package com.equivalentaccess.shared.codex;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link CodexTheme}. */
class CodexThemeTest {
    private static CodexTheme read(String json) {
        return CodexTheme.fromJson(JsonParser.parseString(json).getAsJsonObject());
    }

    @Nested
    @DisplayName("Method fromJson() behaves correctly")
    class FromJson {
        @Test
        void fromJsonOfNothingIsTheDefault() {
            assertEquals(CodexTheme.DEFAULT, read("{}"));
        }

        @Test
        void fromJsonReadsColoursWithAndWithoutAlpha() {
            assertEquals(0xFF102030, read("{\"title\":\"#102030\"}").title());
            assertEquals(0x40102030, read("{\"text\":\"#40102030\"}").text());
        }

        @Test
        void fromJsonKeepsTheDefaultForAWrongColour() {
            assertEquals(
                    CodexTheme.DEFAULT, read("{\"title\":\"red\",\"text\":\"#12\",\"muted\":[]}"));
        }
    }
}
