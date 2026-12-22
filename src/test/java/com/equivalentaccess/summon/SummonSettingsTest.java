package com.equivalentaccess.summon;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SummonSettingsTest {
    private static SummonSettings parse(String json) {
        return SummonSettings.parse(JsonParser.parseString(json).getAsJsonObject());
    }

    @Test
    void theWhitelistIsRead() {
        assertEquals(Set.of("a:b", "c:d"), parse("{\"allowed\": [\"a:b\", \"c:d\"]}").allowed());
    }

    @Test
    void summonsKeepTheirLootUnlessTheFileSaysOtherwise() {
        assertFalse(parse("{\"allowed\": []}").noLoot());
        assertFalse(parse("{}").suppressesLoot(true));
        assertFalse(parse("{\"noLoot\": false}").suppressesLoot(true));
    }

    @Test
    void withNoLootOnlyWhatASigilSummonedDropsNothing() {
        SummonSettings settings = parse("{\"noLoot\": true}");
        assertTrue(settings.suppressesLoot(true));
        assertFalse(settings.suppressesLoot(false), "a creature that was not summoned drops as usual");
    }

    @Test
    void anEmptyFileAndTheSampleAreHarmless() {
        assertTrue(SummonSettings.parse(new JsonObject()).allowed().isEmpty());
        SummonSettings sample = parse(SummonSettings.SAMPLE);
        assertTrue(sample.allowed().isEmpty());
        assertFalse(sample.noLoot());
    }
}
