package com.equivalentaccess.features.chat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.List;
import org.junit.jupiter.api.Test;

class ChatFilterTest {
    static ChatFilter parse(String json) {
        return ChatFilter.parse(JsonParser.parseString(json).getAsJsonObject());
    }

    @Test
    void theDefaultHidesNothing() {
        ChatFilter filter = parse(ChatFilter.SAMPLE);
        assertEquals(0, filter.size());
        assertFalse(filter.hides("Learned spell: mushoku_tensei:water_ball"));
    }

    @Test
    void anEmptyOrMissingFileHidesNothing() {
        assertFalse(ChatFilter.parse(new JsonObject()).hides("anything"));
        assertFalse(ChatFilter.parse(null).hides("anything"));
    }

    @Test
    void aPatternHidesTheLinesItMatchesAndNoOthers() {
        ChatFilter filter = parse("{\"hide\": [\"^Learned spell: mushoku_tensei:\"]}");
        assertTrue(filter.hides("Learned spell: mushoku_tensei:water_arrow"));
        assertFalse(filter.hides("You learned Water Arrow."), "our own friendly message must stay");
        assertFalse(filter.hides("Your Water magic has reached Intermediate rank!"));
    }

    @Test
    void anchoredPatternsOnlyMatchWhereAnchored() {
        ChatFilter filter = parse("{\"hide\": [\"^Learned spell: \"]}");
        assertFalse(filter.hides("A friend said: Learned spell: x"));
    }

    @Test
    void anyOfSeveralPatternsHides() {
        ChatFilter filter = parse("{\"hide\": [\"^one$\", \"two\"]}");
        assertTrue(filter.hides("one"));
        assertTrue(filter.hides("number two here"));
        assertFalse(filter.hides("three"));
    }

    @Test
    void anInvalidPatternIsSkippedAndReportedWithoutBreakingTheOthers() {
        ChatFilter filter = parse("{\"hide\": [\"[unclosed\", \"^ok\"]}");
        assertEquals(List.of("[unclosed"), filter.rejected());
        assertEquals(1, filter.size());
        assertTrue(filter.hides("ok then"));
    }
}
