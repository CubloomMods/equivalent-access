package com.equivalentaccess.features.economy.domain.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link ListRuleEntity}. */
class ListRuleEntityTest {
    /** The enchantments of a stack. */
    private static final DataKeyEntity KEY = new DataKeyEntity("m:ench", Optional.empty());

    /** A price that grows with the level. */
    private static ListPriceEntity grows(long base) {
        return new ListPriceEntity(AmountEntity.of(base), List.of());
    }

    /** The entries read, from pairs of name and whole level. */
    private static ListReadEntity read(Object... pairs) {
        ListReadEntity result = new ListReadEntity(List.of());
        for (int i = 0; i < pairs.length; i += 2) {
            List<ReadEntryEntity> entries = new java.util.ArrayList<>(result.entries());
            entries.add(
                    new ReadEntryEntity(
                            (String) pairs[i], AmountEntity.of((Integer) pairs[i + 1])));
            result = new ListReadEntity(entries);
        }
        return result;
    }

    /** What a rule with these prices makes of a value. */
    private static Optional<AmountEntity> apply(
            Optional<AmountEntity> value,
            Map<String, ListPriceEntity> prices,
            Optional<AmountEntity> perLevel,
            DataReadEntity read) {
        return new ListRuleEntity(KEY, prices, perLevel).apply(value, read, "item");
    }

    /** Cases for {@code apply()}. */
    @Nested
    @DisplayName("Method apply() behaves correctly")
    class Apply {
        /** Each listed entry adds price times level; a short name is the component's mod. */
        @Test
        void applyAddsEachEntryByItsLevel() {
            assertEquals(
                    Optional.of(AmountEntity.of(200 + 300 + 1500)),
                    apply(
                            Optional.of(AmountEntity.of(200)),
                            Map.of("sharp", grows(100), "other:mend", grows(1500)),
                            Optional.empty(),
                            read("m:sharp", 3, "other:mend", 1, "m:unknown", 5)));
        }

        /** Each level above 1 can multiply the price. */
        @Test
        void applyMultipliesPerLevel() {
            assertEquals(
                    Optional.of(AmountEntity.of(400)),
                    apply(
                            Optional.empty(),
                            Map.of("sharp", grows(100)),
                            Optional.of(AmountEntity.of(2)),
                            read("m:sharp", 3)));
        }

        /** A price for each level is used as written, its last one for higher levels. */
        @Test
        void applyUsesThePriceWrittenForALevel() {
            Map<String, ListPriceEntity> prices =
                    Map.of(
                            "sharp",
                            new ListPriceEntity(
                                    AmountEntity.of(100),
                                    List.of(AmountEntity.of(100), AmountEntity.of(250))));

            assertEquals(
                    Optional.of(AmountEntity.of(250)),
                    apply(Optional.empty(), prices, Optional.empty(), read("m:sharp", 2)));
            assertEquals(
                    Optional.of(AmountEntity.of(250)),
                    apply(Optional.empty(), prices, Optional.empty(), read("m:sharp", 9)));
        }

        /** A level with decimals is that share of level 1. */
        @Test
        void applyTakesAShareForADecimalLevel() {
            ListReadEntity half =
                    new ListReadEntity(
                            List.of(new ReadEntryEntity("m:sharp", AmountEntity.of(1, 2))));

            assertEquals(
                    Optional.of(AmountEntity.of(50)),
                    apply(
                            Optional.empty(),
                            Map.of("sharp", grows(100)),
                            Optional.of(AmountEntity.of(2)),
                            half));
        }

        /** A text is one entry of level 1. */
        @Test
        void applyOfATextAddsOneEntry() {
            assertEquals(
                    Optional.of(AmountEntity.of(100)),
                    apply(
                            Optional.empty(),
                            Map.of("sharp", grows(100)),
                            Optional.empty(),
                            new TextReadEntity("m:sharp")));
        }

        /** Nothing listed leaves the value, or none. */
        @Test
        void applyOfNothingListedChangesNothing() {
            assertEquals(
                    Optional.empty(),
                    apply(
                            Optional.empty(),
                            Map.of("sharp", grows(100)),
                            Optional.empty(),
                            read("m:other", 1, "m:sharp", 0)));
        }

        /** A huge price stops at the cap. */
        @Test
        void applyStopsAtTheMostAnItemIsWorth() {
            assertEquals(
                    Optional.of(AmountEntity.of(Long.MAX_VALUE / 4)),
                    apply(
                            Optional.of(AmountEntity.of(5)),
                            Map.of("sharp", grows(1_000_000)),
                            Optional.of(AmountEntity.of(1000)),
                            read("m:sharp", 255, "m:sharp", 255)));
        }
    }
}
