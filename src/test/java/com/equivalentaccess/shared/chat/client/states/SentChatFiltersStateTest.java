package com.equivalentaccess.shared.chat.client.states;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.shared.chat.data.models.ChatFilterModel;
import com.google.gson.JsonParser;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link SentChatFiltersState}. */
class SentChatFiltersStateTest {
    /** Cases for {@code replace()}. */
    @Nested
    @DisplayName("Method replace() behaves correctly")
    class Replace {
        /** Nothing is hidden before the server has spoken. */
        @Test
        void replaceHasNotHappenedSoNothingIsHidden() {
            assertFalse(new SentChatFiltersState().filter().hides("Learned spell: x"));
        }

        /** A new list, as of another server, takes the old one's place. */
        @Test
        void replaceTakesTheOldPatternsAway() {
            SentChatFiltersState state = new SentChatFiltersState();
            state.replace(List.of("^Learned"));
            assertTrue(state.filter().hides("Learned spell: x"));

            state.replace(List.of());

            assertFalse(state.filter().hides("Learned spell: x"));
        }

        /** The datapacks' layers are one list, the highest winning. */
        @Test
        void replaceTakesWhatTheLayersMergeTo() {
            SentChatFiltersState state = new SentChatFiltersState();
            state.replace(
                    ChatFilterModel.fromLayers(
                                    List.of(
                                            JsonParser.parseString("{\"hide\":[\"a\"]}")
                                                    .getAsJsonObject(),
                                            JsonParser.parseString("{\"hide\":[\"b\"]}")
                                                    .getAsJsonObject()))
                            .hide());

            assertTrue(state.filter().hides("b"));
            assertFalse(state.filter().hides("a"));
        }
    }
}
