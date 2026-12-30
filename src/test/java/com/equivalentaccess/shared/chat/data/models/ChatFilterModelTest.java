package com.equivalentaccess.shared.chat.data.models;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.shared.chat.domain.services.ChatFilterService;
import com.equivalentaccess.shared.config.datasources.DefaultFilesDataSource;
import com.equivalentaccess.shared.config.exceptions.ConfigException;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link ChatFilterModel}. */
class ChatFilterModelTest {
    /** The text of the file a new config folder gets under this name. */
    private static String shipped(String name) throws ConfigException {
        return DefaultFilesDataSource.shipped(
                        Constants.Config.SHIPPED_DEFAULTS_ROOT, java.util.List.of(name))
                .get(name);
    }

    /** Reads the text as a chat filter file. */
    private static ChatFilterService parse(String json) {
        return ChatFilterModel.fromJson(JsonParser.parseString(json).getAsJsonObject()).toEntity();
    }

    /** Cases for {@code fromJson()}. */
    @Nested
    @DisplayName("Method fromJson() behaves correctly")
    class FromJsonCalls {
        /** The default hides nothing. */
        @Test
        void fromJsonReadsTheSampleAsHidingNothing() throws ConfigException {
            ChatFilterService filter = parse(shipped("chat_filters.json"));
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
            ChatFilterService filter = parse("{\"hide\": [\"^Learned spell: mushoku_tensei:\"]}");
            assertTrue(filter.hides("Learned spell: mushoku_tensei:water_arrow"));
            assertFalse(
                    filter.hides("You learned Water Arrow."), "our own friendly message must stay");
            assertFalse(filter.hides("Your Water magic has reached Intermediate rank!"));
        }

        /** Anchored patterns only match where anchored. */
        @Test
        void toEntityKeepsAnchors() {
            ChatFilterService filter = parse("{\"hide\": [\"^Learned spell: \"]}");
            assertFalse(filter.hides("A friend said: Learned spell: x"));
        }

        /** Any of several patterns hides. */
        @Test
        void toEntityHidesALineAnyPatternFinds() {
            ChatFilterService filter = parse("{\"hide\": [\"^one$\", \"two\"]}");
            assertTrue(filter.hides("one"));
            assertTrue(filter.hides("number two here"));
            assertFalse(filter.hides("three"));
        }

        /** An invalid pattern is skipped and reported without breaking the others. */
        @Test
        void toEntitySetsInvalidPatternsAside() {
            ChatFilterService filter = parse("{\"hide\": [\"[unclosed\", \"^ok\"]}");
            assertEquals(List.of("[unclosed"), filter.rejected());
            assertTrue(filter.hides("ok then"));
        }
    }
}
