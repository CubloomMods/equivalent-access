package com.equivalentaccess.features.economy.data.models;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.economy.domain.entities.AmountEntity;
import com.equivalentaccess.features.economy.domain.entities.ShippedValuesEntity;
import com.equivalentaccess.shared.config.datasources.JsonResourceDataSource;
import com.equivalentaccess.shared.config.exceptions.ConfigException;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link DefaultValuesModel}. */
class DefaultValuesModelTest {
    /** Reads the text as the shipped values file. */
    private static ShippedValuesEntity read(String json) {
        return DefaultValuesModel.fromJson(JsonParser.parseString(json).getAsJsonObject());
    }

    /** The values the mod ships. */
    private static Map<String, AmountEntity> shipped() throws ConfigException {
        return new JsonResourceDataSource<>(
                        Constants.Value.DEFAULT_VALUES, DefaultValuesModel::fromJson)
                .read()
                .values();
    }

    /** The shipped value of the vanilla item, as a number. */
    private static double worth(Map<String, AmountEntity> values, String item) {
        AmountEntity value = values.get("minecraft:" + item);
        return value.numerator().doubleValue() / value.denominator().doubleValue();
    }

    /** Cases for {@code fromJson()}. */
    @Nested
    @DisplayName("Method fromJson() behaves correctly")
    class FromJson {
        /** Prices, followers and stand-ins are each read. */
        @Test
        void fromJsonReadsPricesFollowersAndWhatSellsAsAnother() {
            ShippedValuesEntity read =
                    read("{\"values\":{\"a:b\":2,\"a:c\":\"a:b\",\"a:d\":{\"learns\":\"a:b\"}}}");

            assertEquals(Map.of("a:b", AmountEntity.of(2)), read.values());
            assertEquals(Map.of("a:c", "a:b"), read.follows());
            assertEquals(Map.of("a:d", "a:b"), read.learns());
        }

        /** A value with a fraction is refused. */
        @Test
        void fromJsonOfAFractionalValueThrows() {
            assertThrows(ArithmeticException.class, () -> read("{\"values\":{\"a:b\":1.5}}"));
        }

        /** The values the mod ships can be read. */
        @Test
        void fromJsonOfTheShippedFileReadsItsAnchors() throws ConfigException {
            Map<String, AmountEntity> values =
                    new JsonResourceDataSource<>(
                                    Constants.Value.DEFAULT_VALUES, DefaultValuesModel::fromJson)
                            .read()
                            .values();

            assertEquals(AmountEntity.of(3), values.get("minecraft:cobblestone"));
            assertEquals(AmountEntity.of(400), values.get("minecraft:raw_iron"));
            assertEquals(AmountEntity.of(8000), values.get("minecraft:diamond"));
            assertTrue(values.values().stream().noneMatch(AmountEntity::isZero));
        }

        /**
         * A block bought and broken never sells for more than it cost, at the shipped 100% to buy
         * and 75% to sell. Each drop count is the most the block gives on average without Fortune,
         * from the game's loot tables.
         */
        @Test
        void fromJsonOfTheShippedFileMakesNoMoneyByBreakingABoughtBlock() throws ConfigException {
            Map<String, AmountEntity> values = shipped();
            Map<String, Map.Entry<String, Double>> drops =
                    Map.ofEntries(
                            Map.entry("lapis_ore", Map.entry("lapis_lazuli", 6.5)),
                            Map.entry("deepslate_lapis_ore", Map.entry("lapis_lazuli", 6.5)),
                            Map.entry("redstone_ore", Map.entry("redstone", 4.5)),
                            Map.entry("deepslate_redstone_ore", Map.entry("redstone", 4.5)),
                            Map.entry("copper_ore", Map.entry("raw_copper", 3.5)),
                            Map.entry("deepslate_copper_ore", Map.entry("raw_copper", 3.5)),
                            Map.entry("cobweb", Map.entry("string", 1.0)),
                            // with shears
                            Map.entry("tall_grass", Map.entry("short_grass", 2.0)),
                            Map.entry("large_fern", Map.entry("fern", 2.0)),
                            Map.entry("brown_mushroom_block", Map.entry("brown_mushroom", 1 / 3.0)),
                            Map.entry("red_mushroom_block", Map.entry("red_mushroom", 1 / 3.0)));

            drops.forEach((block, drop) -> {
                double cost = worth(values, block);
                double sale = worth(values, drop.getKey()) * drop.getValue() * 0.75;

                assertTrue(sale <= cost, block + " costs " + cost + " and its drops sell " + sale);
            });
        }

        /** Crafting rockets from bought paper and gunpowder never makes money. */
        @Test
        void fromJsonOfTheShippedFileMakesNoMoneyByCraftingRockets() throws ConfigException {
            Map<String, AmountEntity> values = shipped();
            // paper is worth its one sugar cane
            double cost = worth(values, "gunpowder") + worth(values, "sugar_cane");

            assertTrue(3 * worth(values, "firework_rocket") * 0.75 <= cost);
        }

        /** No item is listed twice in the shipped file. */
        @Test
        void fromJsonOfTheShippedFileHasNoItemTwice() throws IOException {
            Set<String> seen = new HashSet<>();
            try (JsonReader reader =
                    new JsonReader(
                            new InputStreamReader(
                                    getClass().getResourceAsStream(Constants.Value.DEFAULT_VALUES),
                                    StandardCharsets.UTF_8))) {
                reader.beginObject();
                reader.nextName();
                reader.beginObject();
                while (reader.hasNext()) {
                    String id = reader.nextName();
                    assertTrue(seen.add(id), id);
                    reader.skipValue();
                }
            }
        }
    }
}
