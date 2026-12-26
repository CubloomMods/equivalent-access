package com.equivalentaccess.features.summon.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Enums;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link LootRule}. */
class LootRuleTest {
    /** Cases for {@code keepChance()}. */
    @Nested
    @DisplayName("Method keepChance() behaves correctly")
    class KeepChance {
        /** Only the named drops are thinned. */
        @Test
        void keepChanceThinsOnlyNamedDrops() {
            LootRule rule =
                    new LootRule(Enums.LootMode.FULL, Map.of("m:stone", 0.25), Optional.empty());

            assertEquals(0.25, rule.keepChance("m:stone"));
            assertEquals(1.0, rule.keepChance("m:bone"));
        }

        /** No loot drops nothing, whatever the chances say. */
        @Test
        void keepChanceIsZeroWithoutLoot() {
            LootRule rule =
                    new LootRule(Enums.LootMode.NONE, Map.of("m:stone", 1.0), Optional.empty());

            assertEquals(0.0, rule.keepChance("m:stone"));
            assertEquals(0.0, rule.keepChance("m:bone"));
        }
    }

    /** Cases for {@code counts()}. */
    @Nested
    @DisplayName("Method counts() behaves correctly")
    class Counts {
        /** Gear the price never counted stays behind; the creature's own loot does not. */
        @Test
        void countsOnlyPricedDropsAndOwnLoot() {
            LootRule rule =
                    new LootRule(Enums.LootMode.FULL, Map.of(), Optional.of(Set.of("m:bone")));

            assertTrue(rule.counts("m:bone", Set.of()));
            assertTrue(rule.counts("m:wool", Set.of("m:wool")));
            assertFalse(rule.counts("m:sword", Set.of("m:wool")));
        }

        /** Without a survey nothing is taken away. */
        @Test
        void countsEverythingWhenThePricedDropsAreUnknown() {
            assertTrue(
                    new LootRule(Enums.LootMode.FULL, Map.of(), Optional.empty())
                            .counts("m:sword", Set.of()));
        }
    }
}
