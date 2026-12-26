package com.equivalentaccess.features.bestiary.sigil.domain.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Enums;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link LootRuleEntity}. */
class LootRuleEntityTest {
    /** Cases for {@code keepChance()}. */
    @Nested
    @DisplayName("Method keepChance() behaves correctly")
    class KeepChance {
        /** Only the named drops are thinned. */
        @Test
        void keepChanceThinsOnlyNamedDrops() {
            LootRuleEntity rule = new LootRuleEntity(Enums.LootMode.FULL, Map.of("m:stone", 0.25));

            assertEquals(0.25, rule.keepChance("m:stone"));
            assertEquals(1.0, rule.keepChance("m:bone"));
        }

        /** No loot drops nothing, whatever the chances say. */
        @Test
        void keepChanceIsZeroWithoutLoot() {
            LootRuleEntity rule = new LootRuleEntity(Enums.LootMode.NONE, Map.of("m:stone", 1.0));

            assertEquals(0.0, rule.keepChance("m:stone"));
            assertEquals(0.0, rule.keepChance("m:bone"));
        }
    }

    /** Cases for {@code keeps()}. */
    @Nested
    @DisplayName("Method keeps() behaves correctly")
    class Keeps {
        /** A summon that drops nothing still returns what it carried. */
        @Test
        void keepsReturnsCarriedItemsWhenSummonsDropNothing() {
            LootRuleEntity rule = new LootRuleEntity(Enums.LootMode.NONE, Map.of());

            assertTrue(rule.keeps(true, "m:sword", 0.0));
            assertFalse(rule.keeps(false, "m:sword", 0.0));
        }

        /** A keep chance reaches only what the death made. */
        @Test
        void keepsThinsOnlyWhatTheDeathMade() {
            LootRuleEntity rule = new LootRuleEntity(Enums.LootMode.FULL, Map.of("m:sword", 0.0));

            assertTrue(rule.keeps(true, "m:sword", 0.5));
            assertFalse(rule.keeps(false, "m:sword", 0.5));
        }

        /** A roll at the chance drops the item, and one under it keeps it. */
        @Test
        void keepsNeedsARollUnderTheChance() {
            LootRuleEntity rule = new LootRuleEntity(Enums.LootMode.FULL, Map.of("m:sword", 0.5));

            assertTrue(rule.keeps(false, "m:sword", 0.49));
            assertFalse(rule.keeps(false, "m:sword", 0.5));
        }
    }
}
