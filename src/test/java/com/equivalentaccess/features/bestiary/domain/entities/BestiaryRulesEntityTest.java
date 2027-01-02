package com.equivalentaccess.features.bestiary.domain.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.bestiary.data.models.OverrideModel;
import com.equivalentaccess.features.bestiary.data.models.RulesModel;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link BestiaryRulesEntity}. */
class BestiaryRulesEntityTest {
    /** The rules a file with this text gives. */
    private static BestiaryRulesEntity rules(String json) {
        return RulesModel.fromJson(JsonParser.parseString(json).getAsJsonObject()).rules();
    }

    /** The settings a creature file with this text gives. */
    private static CreatureOverrideEntity own(String json) {
        return OverrideModel.fromJson(JsonParser.parseString(json).getAsJsonObject()).override();
    }

    /** A creature's settings when a pack says nothing. */
    private static CreatureSettingsEntity plain(String entityId) {
        return BestiaryRulesEntity.DEFAULT.resolve(entityId, false, CreatureOverrideEntity.NOTHING);
    }

    /** Cases for {@code sources()}. */
    @Nested
    @DisplayName("Method sources() behaves correctly")
    class Sources {
        /** A mod's fixed price is not credited once the creature's percentage replaces it. */
        @Test
        void sourcesWithAPercentOverAModsPriceCreditsNoPrice() {
            BestiaryRulesEntity rules =
                    RulesModel.fromJson(
                                    JsonParser.parseString("{\"mods\": {\"m\": {\"price\": 5}}}")
                                            .getAsJsonObject())
                            .rules();
            CreatureOverrideEntity own =
                    OverrideModel.fromJson(
                                    JsonParser.parseString("{\"pricePercent\": 200}")
                                            .getAsJsonObject())
                            .override();

            Map<String, Enums.SettingSource> sources = rules.sources("m:x", own);

            assertEquals(Enums.SettingSource.AUTOMATIC, sources.get("price"));
            assertEquals(Enums.SettingSource.CREATURE, sources.get("pricePercent"));
        }

        /** Each setting names the most specific layer that said it. */
        @Test
        void sourcesNamesTheLayerThatDecided() {
            BestiaryRulesEntity rules =
                    rules("{\"profitPercent\": 5, \"mods\": {\"minecraft\": {\"price\": 9}}}");

            var sources = rules.sources("minecraft:warden", own("{\"kills\": 2}"));

            assertEquals(Enums.SettingSource.CREATURE, sources.get("kills"));
            assertEquals(Enums.SettingSource.MOD, sources.get("price"));
            assertEquals(Enums.SettingSource.RULES, sources.get("profitPercent"));
            assertEquals(Enums.SettingSource.BUILT_IN, sources.get("trophy"));
            assertEquals(Enums.SettingSource.AUTOMATIC, sources.get("shown"));
        }
    }

    /** Cases for {@code resolve()}. */
    @Nested
    @DisplayName("Method resolve() behaves correctly")
    class Resolve {
        /** A creature nobody configured works with no setup. */
        @Test
        void resolveGivesAnyCreatureASigilByDefault() {
            CreatureSettingsEntity settings = plain("some_mod:beast");

            assertTrue(settings.shown());
            assertTrue(settings.sigil());
            assertEquals(10, settings.kills());
            assertEquals(25, settings.profitPercent());
            assertEquals(Optional.empty(), settings.price());
            assertEquals(Enums.LootMode.FULL, settings.loot());
        }

        /** A tagged boss needs fewer kills. */
        @Test
        void resolveTreatsATaggedCreatureAsABoss() {
            CreatureSettingsEntity settings =
                    BestiaryRulesEntity.DEFAULT.resolve(
                            "m:boss", true, CreatureOverrideEntity.NOTHING);

            assertTrue(settings.boss());
            assertEquals(3, settings.kills());
        }

        /** The choices the mod ships. */
        @Test
        void resolveAppliesTheBuiltInChoices() {
            assertFalse(plain("minecraft:ender_dragon").sigil());
            assertEquals(List.of("minecraft:nether_star"), plain("minecraft:wither").codeDrops());
            assertTrue(plain("minecraft:warden").boss());
            assertEquals(
                    Optional.of("equivalent_access:elder_guardian_eye"),
                    plain("minecraft:elder_guardian").trophy());
        }

        /** Creature over mod over shared rules, setting by setting. */
        @Test
        void resolveLetsTheMoreSpecificLayerWin() {
            BestiaryRulesEntity rules =
                    rules(
                            "{\"killsToUnlock\": 4, \"mods\": {\"m\": {\"kills\": 6, \"price\": 50,"
                                    + " \"keep\": {\"m:a\": 0.5, \"m:b\": 0.5}}}}");

            CreatureSettingsEntity settings =
                    rules.resolve("m:x", false, own("{\"kills\": 8, \"keep\": {\"m:b\": 0}}"));

            assertEquals(8, settings.kills());
            assertEquals(Optional.of(50L), settings.price());
            assertEquals(Map.of("m:a", 0.5, "m:b", 0.0), settings.keep());
            assertEquals(6, rules.resolve("m:y", false, CreatureOverrideEntity.NOTHING).kills());
            assertEquals(4, rules.resolve("o:y", false, CreatureOverrideEntity.NOTHING).kills());
        }

        /** Loot and margin follow the same order of layers. */
        @Test
        void resolveLayersLootAndMargin() {
            BestiaryRulesEntity rules =
                    rules(
                            "{\"loot\": \"none\", \"profitPercent\": 5,"
                                    + " \"mods\": {\"m\": {\"loot\": \"full\"}}}");

            CreatureSettingsEntity own =
                    rules.resolve("m:x", false, own("{\"profitPercent\": 50}"));
            CreatureSettingsEntity other =
                    rules.resolve("o:x", false, CreatureOverrideEntity.NOTHING);

            assertEquals(Enums.LootMode.FULL, own.loot());
            assertEquals(50, own.profitPercent());
            assertEquals(Enums.LootMode.NONE, other.loot());
            assertEquals(5, other.profitPercent());
        }

        /** A boss has its own list, and a creature's list replaces either. */
        @Test
        void resolvePicksTheMilestones() {
            BestiaryRulesEntity rules = BestiaryRulesEntity.DEFAULT;

            assertEquals(
                    2,
                    rules.resolve("m:x", false, CreatureOverrideEntity.NOTHING)
                            .milestones()
                            .size());
            assertEquals(
                    "Champion",
                    rules.resolve("m:x", true, CreatureOverrideEntity.NOTHING)
                            .milestones()
                            .get(0)
                            .name());
            assertEquals(
                    List.of(),
                    rules.resolve("m:x", true, own("{\"milestones\": []}")).milestones());
        }

        /** Out of the box a milestone pays once and the sigil's price stays. */
        @Test
        void resolvePaysCoinsWithoutADiscountByDefault() {
            var milestones =
                    BestiaryRulesEntity.DEFAULT
                            .resolve("m:x", false, CreatureOverrideEntity.NOTHING)
                            .milestones();

            assertEquals(
                    List.of(5_000L, 10_000L), milestones.stream().map(m -> m.coins()).toList());
            assertTrue(milestones.stream().allMatch(m -> m.discount() == 0));
        }

        /** Turning sigils off leaves the ones a mod or creature asks for. */
        @Test
        void resolveLetsACreatureKeepItsSigilWhenSigilsAreOff() {
            BestiaryRulesEntity rules = rules("{\"sigils\": false}");

            assertFalse(rules.resolve("m:x", false, CreatureOverrideEntity.NOTHING).sigil());
            assertTrue(rules.resolve("m:x", false, own("{\"sigil\": true}")).sigil());
        }

        /** A pack can take back what the mod ships. */
        @Test
        void resolveLetsACreatureFileReplaceTheBuiltInChoices() {
            BestiaryRulesEntity rules = BestiaryRulesEntity.DEFAULT;

            assertEquals(
                    Optional.empty(),
                    rules.resolve("minecraft:warden", false, own("{\"trophy\": \"none\"}"))
                            .trophy());
            assertEquals(
                    List.of(),
                    rules.resolve("minecraft:wither", false, own("{\"codeDrops\": []}"))
                            .codeDrops());
            assertTrue(
                    rules.resolve("minecraft:ender_dragon", false, own("{\"sigil\": true}"))
                            .sigil());
        }

        /**
         * The settings of a creature whose mod says {@code mod} and whose file says {@code own}.
         */
        private static CreatureSettingsEntity priced(String mod, String own) {
            JsonObject rules =
                    JsonParser.parseString("{\"mods\": {\"m\": " + mod + "}}").getAsJsonObject();
            return RulesModel.fromJson(rules)
                    .rules()
                    .resolve(
                            "m:x",
                            false,
                            OverrideModel.fromJson(JsonParser.parseString(own).getAsJsonObject())
                                    .override());
        }

        /** A creature's percentage takes the place of its mod's fixed price. */
        @Test
        void resolveWithAPercentOverAModsPriceDropsThePrice() {
            CreatureSettingsEntity settings = priced("{\"price\": 500}", "{\"pricePercent\": 200}");

            assertEquals(Optional.empty(), settings.price());
            assertEquals(200, settings.pricePercent());
        }

        /** A creature's fixed price takes the place of its mod's percentage. */
        @Test
        void resolveWithAPriceOverAModsPercentDropsThePercent() {
            CreatureSettingsEntity settings = priced("{\"pricePercent\": 200}", "{\"price\": 500}");

            assertEquals(Optional.of(500L), settings.price());
            assertEquals(100, settings.pricePercent());
        }

        /** A creature that says neither keeps what its mod says. */
        @Test
        void resolveWithoutEitherKeepsTheModsPercent() {
            assertEquals(200, priced("{\"pricePercent\": 200}", "{}").pricePercent());
        }
    }
}
