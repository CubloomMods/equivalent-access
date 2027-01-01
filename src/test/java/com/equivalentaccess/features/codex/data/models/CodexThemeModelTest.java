package com.equivalentaccess.features.codex.data.models;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.codex.domain.entities.CodexThemeEntity;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link CodexThemeModel}. */
class CodexThemeModelTest {
    /** Reads the text as a theme file. */
    private static CodexThemeEntity read(String json) {
        return CodexThemeModel.fromJson(JsonParser.parseString(json).getAsJsonObject());
    }

    /** Cases for {@code fromJson()}. */
    @Nested
    @DisplayName("Method fromJson() behaves correctly")
    class FromJson {
        /** An empty theme keeps every built-in colour. */
        @Test
        void fromJsonOfNothingIsTheDefault() {
            assertEquals(CodexThemeEntity.DEFAULT, read("{}"));
        }

        /** Icons and badge colours are the pack's where it gives good ones. */
        @Test
        void fromJsonReadsIconsAndBadges() {
            CodexThemeEntity theme =
                    read(
                            "{\"icons\":{\"tab.bestiary\":\"a:b\",\"seal\":\"not an id\"},"
                                    + "\"badges\":[\"#102030\"]}");

            assertEquals("a:b", theme.icon("tab.bestiary", "x:y"));
            assertEquals("x:y", theme.icon("seal", "x:y"));
            assertEquals(java.util.List.of(0xFF102030), theme.badges());
        }

        /** No colour to draw a badge with is no list at all. */
        @Test
        void fromJsonKeepsTheBadgesUnderAnEmptyList() {
            assertEquals(CodexThemeEntity.DEFAULT.badges(), read("{\"badges\":[]}").badges());
        }

        /** A pack's frame may be thicker, within what a tab can cover. */
        @Test
        void fromJsonReadsTabJoin() {
            assertEquals(5, read("{\"tabJoin\":5}").tabJoin());
            assertEquals(8, read("{\"tabJoin\":40}").tabJoin());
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
                    CodexThemeEntity.DEFAULT,
                    read("{\"title\":\"red\",\"text\":\"#12\",\"muted\":[]}"));
        }

        /** The Chronicle's fades and animations are a resource pack's to set. */
        @Test
        void fromJsonReadsTheChroniclesLookAndKeepsNumbersInBounds() {
            CodexThemeEntity theme =
                    read(
                            "{\"fade\":\"#80000000\",\"inkTicks\":0,\"coinTicks\":-3,"
                                    + "\"coinsOfAKind\":99,\"stampTicks\":\"soon\"}");

            assertEquals(0x80000000, theme.fade());
            assertEquals(0, theme.inkTicks());
            assertEquals(0, theme.coinTicks());
            assertEquals(20, theme.coinsOfAKind());
            assertEquals(CodexThemeEntity.DEFAULT.stampTicks(), theme.stampTicks());
        }
    }
}
