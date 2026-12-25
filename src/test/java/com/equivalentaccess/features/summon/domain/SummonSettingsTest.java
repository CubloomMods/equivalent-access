package com.equivalentaccess.features.summon.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.SummonConstants;
import com.equivalentaccess.features.summon.data.SummonSettingsModel;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.Set;
import org.junit.jupiter.api.Test;

class SummonSettingsTest {
    private static SummonSettings parse(String json) {
        return SummonSettingsModel.fromJson(JsonParser.parseString(json).getAsJsonObject())
                .toEntity();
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
        assertFalse(
                settings.suppressesLoot(false), "a creature that was not summoned drops as usual");
    }

    @Test
    void lootCutsThinOutOnlyTheNamedDropsOfTheNamedCreatures() {
        SummonSettings s =
                parse(
                        "{\"lootCuts\": [{\"entities\": [\"m:goblin\"], \"items\": [\"m:stone\"], \"keep\": 0.25}]}");
        assertEquals(0.25, s.keepChance("m:goblin", "m:stone"));
        assertEquals(1.0, s.keepChance("m:goblin", "minecraft:bone"), "other items are untouched");
        assertEquals(1.0, s.keepChance("m:dragon", "m:stone"), "other creatures are untouched");
    }

    @Test
    void aCutWithoutItemsAppliesToEveryItemAndCutsMultiply() {
        SummonSettings s =
                parse(
                        "{\"lootCuts\": [{\"entities\": [\"m:a\"], \"keep\": 0.5}, {\"entities\": [\"m:a\"], \"items\": [\"m:x\"], \"keep\": 0.5}]}");
        assertEquals(0.5, s.keepChance("m:a", "m:y"));
        assertEquals(0.25, s.keepChance("m:a", "m:x"));
    }

    @Test
    void keepIsClampedAndNoCutsMeansEverythingIsKept() {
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

    @Test
    void anEmptyFileAndTheSampleAreHarmless() {
        assertTrue(SummonSettingsModel.fromJson(new JsonObject()).toEntity().allowed().isEmpty());
        SummonSettings sample = parse(SummonConstants.SAMPLE);
        assertTrue(sample.allowed().isEmpty());
        assertFalse(sample.noLoot());
    }
}
