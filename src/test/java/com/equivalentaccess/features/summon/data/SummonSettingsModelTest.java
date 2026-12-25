package com.equivalentaccess.features.summon.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.SummonConstants;
import com.equivalentaccess.features.summon.domain.SummonSettings;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link SummonSettingsModel}. */
class SummonSettingsModelTest {
    private static SummonSettings parse(String json) {
        return SummonSettingsModel.fromJson(JsonParser.parseString(json).getAsJsonObject())
                .toEntity();
    }

    /** Cases for {@code fromJson()}. */
    @Nested
    @DisplayName("Method fromJson() behaves correctly")
    class FromJsonCalls {
        /** The whitelist is read. */
        @Test
        void fromJsonReadsTheWhitelist() {
            assertEquals(
                    Set.of("a:b", "c:d"), parse("{\"allowed\": [\"a:b\", \"c:d\"]}").allowed());
        }

        /** Summons keep their loot unless the file says otherwise. */
        @Test
        void fromJsonKeepsLootByDefault() {
            assertFalse(parse("{\"allowed\": []}").noLoot());
            assertFalse(parse("{}").suppressesLoot(true));
            assertFalse(parse("{\"noLoot\": false}").suppressesLoot(true));
        }

        /** Keep is clamped and no cuts means everything is kept. */
        @Test
        void fromJsonClampsTheKeepChance() {
            assertEquals(1.0, parse("{}").keepChance("m:a", "m:x"));
            assertEquals(
                    0.0,
                    parse("{\"lootCuts\": [{\"entities\": [\"m:a\"], \"keep\": -3}]}")
                            .keepChance("m:a", "m:x"));
            assertEquals(
                    1.0,
                    parse("{\"lootCuts\": [{\"entities\": [\"m:a\"], \"keep\": 7}]}")
                            .keepChance("m:a", "m:x"));
        }

        /** An empty file and the sample are harmless. */
        @Test
        void fromJsonReadsTheSampleAsHarmless() {
            assertTrue(
                    SummonSettingsModel.fromJson(new JsonObject()).toEntity().allowed().isEmpty());
            SummonSettings sample = parse(SummonConstants.SAMPLE);
            assertTrue(sample.allowed().isEmpty());
            assertFalse(sample.noLoot());
        }
    }
}
