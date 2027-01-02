package com.equivalentaccess.features.bestiary.domain.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.features.bestiary.data.models.OverrideModel;
import com.equivalentaccess.features.bestiary.domain.entities.BestiaryRulesEntity;
import com.equivalentaccess.features.bestiary.domain.entities.CreatureOverrideEntity;
import com.equivalentaccess.features.bestiary.domain.entities.DropSurveyEntity;
import com.google.gson.JsonParser;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link SigilPriceCalculator}. */
class SigilPriceCalculatorTest {
    /** The money each sellable item pays. */
    private static final Map<String, Double> VALUES =
            Map.of("m:rod", 100.0, "m:gem", 1000.0, "minecraft:nether_star", 1000.0);

    /** The sigil price of a creature dropping these counts. */
    private static long price(String id, boolean boss, String own, Map<String, Double> counts) {
        CreatureOverrideEntity override =
                OverrideModel.fromJson(JsonParser.parseString(own).getAsJsonObject()).override();
        return SigilPriceCalculator.of(
                id,
                BestiaryRulesEntity.DEFAULT.resolve(id, boss, override),
                new DropSurveyEntity(counts, counts),
                item -> Optional.ofNullable(VALUES.get(item)),
                BestiaryRulesEntity.DEFAULT);
    }

    /** The price of a creature with these settings and this loot, seen this often. */
    private static long price(String own, Map<String, Double> loot, Map<String, Double> shares) {
        CreatureOverrideEntity override =
                OverrideModel.fromJson(JsonParser.parseString(own).getAsJsonObject()).override();
        return SigilPriceCalculator.of(
                "m:x",
                BestiaryRulesEntity.DEFAULT.resolve("m:x", false, override),
                new DropSurveyEntity(loot, shares),
                item -> Optional.ofNullable(VALUES.get(item)),
                BestiaryRulesEntity.DEFAULT);
    }

    /** Cases for {@code dropped()}. */
    @Nested
    @DisplayName("Method dropped() behaves correctly")
    class Dropped {
        /** What one kill gives of this loot, for a creature with these settings. */
        private static DropSurveyEntity dropped(String own, Map<String, Double> loot) {
            CreatureOverrideEntity override =
                    OverrideModel.fromJson(JsonParser.parseString(own).getAsJsonObject())
                            .override();
            return SigilPriceCalculator.dropped(
                    BestiaryRulesEntity.DEFAULT.resolve("m:x", false, override),
                    new DropSurveyEntity(loot, Map.of("m:rod", 0.25)));
        }

        /** An item the loot gives and code adds too counts both, on every kill. */
        @Test
        void droppedAddsOneToWhatTheLootAlreadyGives() {
            String own = "{\"codeDrops\": [\"m:rod\"]}";

            DropSurveyEntity result = dropped(own, Map.of("m:rod", 0.5));

            assertEquals(Map.of("m:rod", 1.5), result.counts());
            assertEquals(Map.of("m:rod", 1.0), result.shares());
        }

        /** A trophy the loot does not give counts one, beside the loot as it was. */
        @Test
        void droppedAddsATrophyToTheLoot() {
            DropSurveyEntity result = dropped("{\"trophy\": \"m:horn\"}", Map.of("m:rod", 0.5));

            assertEquals(Map.of("m:rod", 0.5, "m:horn", 1.0), result.counts());
            assertEquals(Map.of("m:rod", 0.25, "m:horn", 1.0), result.shares());
        }

        /** Keep chances and loot settings take nothing from what the page shows. */
        @Test
        void droppedLeavesTheSettingsToThePrice() {
            String own = "{\"loot\": \"none\", \"keep\": {\"m:rod\": 0}}";

            assertEquals(Map.of("m:rod", 0.5), dropped(own, Map.of("m:rod", 0.5)).counts());
        }
    }

    /** Cases for {@code of()}. */
    @Nested
    @DisplayName("Method of() behaves correctly")
    class Of {
        /** Drops worth 125% of the price: farming earns a quarter. */
        @Test
        void ofLeavesTheMarginOnTopOfThePrice() {
            assertEquals(40, price("m:x", false, "{}", Map.of("m:rod", 0.5)));
        }

        /** The pack's margin and fixed price are obeyed. */
        @Test
        void ofUsesThePacksMarginOrPrice() {
            Map<String, Double> one = Map.of("m:rod", 1.0);

            assertEquals(200, price("m:x", false, "{\"profitPercent\": -50}", one));
            assertEquals(7, price("m:x", false, "{\"price\": 7}", one));
        }

        /** Nothing to sell costs the flat price, which makes no money. */
        @Test
        void ofChargesTheEmptyPriceForNothingToSell() {
            assertEquals(200, price("m:x", false, "{}", Map.of()));
            assertEquals(200, price("m:x", false, "{}", Map.of("m:junk", 3.0)));
            assertEquals(200, price("m:x", false, "{\"loot\": \"none\"}", Map.of("m:rod", 1.0)));
        }

        /** A drop rarer than the counted chance comes on top of the price. */
        @Test
        void ofLeavesOutADropTooRareToExpect() {
            Map<String, Double> loot = Map.of("m:rod", 1.0, "m:gem", 0.05);
            Map<String, Double> shares = Map.of("m:rod", 1.0, "m:gem", 0.05);

            assertEquals(
                    price("m:x", false, "{}", Map.of("m:rod", 1.0)), price("{}", loot, shares));
            assertTrue(price("{\"countedChance\": 0}", loot, shares) > price("{}", loot, shares));
        }

        /** A creature that only drops rarely is still priced by what it drops. */
        @Test
        void ofCountsRareDropsWhenThereIsNothingElseToSell() {
            Map<String, Double> loot = Map.of("m:rod", 0.05);

            assertEquals(price("m:x", false, "{}", loot), price("{}", loot, loot));
        }

        /** A drop worth almost nothing still cannot be free. */
        @Test
        void ofNeverGoesBelowOne() {
            assertEquals(1, price("m:x", false, "{}", Map.of("m:rod", 0.001)));
        }

        /** Drops added by code and chances count. */
        @Test
        void ofCountsCodeDropsAndKeepChances() {
            assertEquals(800, price("minecraft:wither", true, "{}", Map.of()));
            assertEquals(
                    40, price("m:x", false, "{\"keep\": {\"m:rod\": 0.5}}", Map.of("m:rod", 1.0)));
        }

        /** A modded boss with unpriced drops is never cheap; priced, it follows its drops. */
        @Test
        void ofHoldsAModdedBossToTheMinimumUntilItsDropsArePriced() {
            assertEquals(100_000, price("m:boss", true, "{}", Map.of("m:junk", 1.0, "m:rod", 1.0)));
            assertEquals(80, price("m:boss", true, "{}", Map.of("m:rod", 1.0)));
            assertEquals(200, price("minecraft:boss", true, "{}", Map.of("m:junk", 1.0)));
        }
    }

    /** Cases for {@code scaled()}. */
    @Nested
    @DisplayName("Method scaled() behaves correctly")
    class Scaled {
        /** The percentage applies, and a price never becomes free. */
        @Test
        void scaledWithAPercentageNeverGoesBelowOne() {
            assertEquals(200, SigilPriceCalculator.scaled(100, 200));
            assertEquals(1, SigilPriceCalculator.scaled(100, 0));
        }

        /** No price stays no price, and a price still being worked out stays so. */
        @Test
        void scaledWithoutAPriceKeepsIt() {
            assertEquals(0, SigilPriceCalculator.scaled(0, 200));
            assertEquals(-1, SigilPriceCalculator.scaled(-1, 200));
        }
    }

    /** Cases for {@code of()} with a percentage of the creature's own. */
    @Nested
    @DisplayName("Class SigilPriceCalculator behaves correctly")
    class Percentages {
        /** Two hundred is twice the worked out price, and fifty is half. */
        @Test
        void ofWithAPricePercentScalesTheWorkedOutPrice() {
            Map<String, Double> rod = Map.of("m:rod", 1.0);

            long usual = price("m:x", false, "{}", rod);

            assertEquals(usual * 2, price("m:x", false, "{\"pricePercent\": 200}", rod));
            assertEquals(usual / 2, price("m:x", false, "{\"pricePercent\": 50}", rod));
        }

        /** A fixed price is what it says. */
        @Test
        void ofWithAFixedPriceIgnoresThePricePercent() {
            String both = "{\"price\": 500, \"pricePercent\": 200}";

            assertEquals(500, price("m:x", false, both, Map.of("m:rod", 1.0)));
        }

        /** The smallest percentage still costs something. */
        @Test
        void ofWithATinyPricePercentCostsAtLeastOne() {
            assertEquals(1, price("m:x", false, "{\"pricePercent\": 1}", Map.of("m:rod", 0.01)));
        }
    }
}
