package com.equivalentaccess.features.summon.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.features.summon.data.SummonSettingsModel;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link SummonSettings}. */
class SummonSettingsTest {
    private static SummonSettings parse(String json) {
        return SummonSettingsModel.fromJson(JsonParser.parseString(json).getAsJsonObject())
                .toEntity();
    }

    /** Cases for {@code suppressesLoot()}. */
    @Nested
    @DisplayName("Method suppressesLoot() behaves correctly")
    class SuppressesLootCalls {
        /** With no loot only what a sigil summoned drops nothing. */
        @Test
        void suppressesLootOnlyForSummonedCreatures() {
            SummonSettings settings = parse("{\"noLoot\": true}");
            assertTrue(settings.suppressesLoot(true));
            assertFalse(
                    settings.suppressesLoot(false),
                    "a creature that was not summoned drops as usual");
        }
    }

    /** Cases for {@code keepChance()}. */
    @Nested
    @DisplayName("Method keepChance() behaves correctly")
    class KeepChanceCalls {
        /** Loot cuts thin out only the named drops of the named creatures. */
        @Test
        void keepChanceCutsOnlyNamedDropsOfNamedCreatures() {
            SummonSettings s =
                    parse(
                            "{\"lootCuts\": [{\"entities\": [\"m:goblin\"], \"items\": [\"m:stone\"], \"keep\": 0.25}]}");
            assertEquals(0.25, s.keepChance("m:goblin", "m:stone"));
            assertEquals(
                    1.0, s.keepChance("m:goblin", "minecraft:bone"), "other items are untouched");
            assertEquals(1.0, s.keepChance("m:dragon", "m:stone"), "other creatures are untouched");
        }

        /** A cut without items applies to every item and cuts multiply. */
        @Test
        void keepChanceMultipliesMatchingCuts() {
            SummonSettings s =
                    parse(
                            "{\"lootCuts\": [{\"entities\": [\"m:a\"], \"keep\": 0.5}, {\"entities\": [\"m:a\"], \"items\": [\"m:x\"], \"keep\": 0.5}]}");
            assertEquals(0.5, s.keepChance("m:a", "m:y"));
            assertEquals(0.25, s.keepChance("m:a", "m:x"));
        }
    }
}
