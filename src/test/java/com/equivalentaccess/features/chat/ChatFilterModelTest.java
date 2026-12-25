package com.equivalentaccess.features.chat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.ChatConstants;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link ChatFilterModel}. */
class ChatFilterModelTest {
    private static ChatFilter parse(String json) {
        return ChatFilterModel.fromJson(JsonParser.parseString(json).getAsJsonObject()).toEntity();
    }

    /** Cases for {@code fromJson()}. */
    @Nested
    @DisplayName("Method fromJson() behaves correctly")
    class FromJsonCalls {
        /** The default hides nothing. */
        @Test
        void fromJsonReadsTheSampleAsHidingNothing() {
            ChatFilter filter = parse(ChatConstants.SAMPLE);
            assertEquals(0, filter.size());
            assertFalse(filter.hides("Learned spell: mushoku_tensei:water_ball"));
        }

        /** An empty or missing file hides nothing. */
        @Test
        void fromJsonReadsAMissingListAsHidingNothing() {
            assertFalse(ChatFilterModel.fromJson(new JsonObject()).toEntity().hides("anything"));
            assertFalse(ChatFilterModel.fromJson(null).toEntity().hides("anything"));
        }
    }

    /** Cases for {@code toEntity()}. */
    @Nested
    @DisplayName("Method toEntity() behaves correctly")
    class ToEntityCalls {
        /** A pattern hides the lines it matches and no others. */
        @Test
        void toEntityCompilesAPatternThatHidesOnlyItsMatches() {
            ChatFilter filter = parse("{\"hide\": [\"^Learned spell: mushoku_tensei:\"]}");
            assertTrue(filter.hides("Learned spell: mushoku_tensei:water_arrow"));
            assertFalse(
                    filter.hides("You learned Water Arrow."), "our own friendly message must stay");
            assertFalse(filter.hides("Your Water magic has reached Intermediate rank!"));
        }

        /** Anchored patterns only match where anchored. */
        @Test
        void toEntityKeepsAnchors() {
            ChatFilter filter = parse("{\"hide\": [\"^Learned spell: \"]}");
            assertFalse(filter.hides("A friend said: Learned spell: x"));
        }

        /** Any of several patterns hides. */
        @Test
        void toEntityHidesALineAnyPatternFinds() {
            ChatFilter filter = parse("{\"hide\": [\"^one$\", \"two\"]}");
            assertTrue(filter.hides("one"));
            assertTrue(filter.hides("number two here"));
            assertFalse(filter.hides("three"));
        }

        /** An invalid pattern is skipped and reported without breaking the others. */
        @Test
        void toEntitySetsInvalidPatternsAside() {
            ChatFilter filter = parse("{\"hide\": [\"[unclosed\", \"^ok\"]}");
            assertEquals(List.of("[unclosed"), filter.rejected());
            assertEquals(1, filter.size());
            assertTrue(filter.hides("ok then"));
        }
    }
}
