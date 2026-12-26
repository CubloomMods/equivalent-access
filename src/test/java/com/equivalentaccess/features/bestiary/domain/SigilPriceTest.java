package com.equivalentaccess.features.bestiary.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.bestiary.data.OverrideModel;
import com.google.gson.JsonParser;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link SigilPrice}. */
class SigilPriceTest {
    private static final Map<String, Double> VALUES =
            Map.of("m:rod", 100.0, "minecraft:nether_star", 1000.0);

    private static long price(String id, boolean boss, String own, Map<String, Double> counts) {
        CreatureOverride override =
                OverrideModel.fromJson(JsonParser.parseString(own).getAsJsonObject()).override();
        return SigilPrice.of(
                id,
                BestiaryRules.DEFAULT.resolve(id, boss, override),
                new DropSurvey(counts, counts),
                item -> Optional.ofNullable(VALUES.get(item)),
                BestiaryRules.DEFAULT);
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
            assertEquals(20, price("m:x", false, "{}", Map.of()));
            assertEquals(20, price("m:x", false, "{}", Map.of("m:junk", 3.0)));
            assertEquals(20, price("m:x", false, "{\"loot\": \"none\"}", Map.of("m:rod", 1.0)));
        }

        /** A drop worth almost nothing still cannot be free. */
        @Test
        void ofNeverGoesBelowOneCopper() {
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
            assertEquals(10_000, price("m:boss", true, "{}", Map.of("m:junk", 1.0, "m:rod", 1.0)));
            assertEquals(80, price("m:boss", true, "{}", Map.of("m:rod", 1.0)));
            assertEquals(20, price("minecraft:boss", true, "{}", Map.of("m:junk", 1.0)));
        }
    }
}
