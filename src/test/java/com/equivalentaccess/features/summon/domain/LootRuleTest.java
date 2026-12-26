package com.equivalentaccess.features.summon.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Enums;
import java.util.Map;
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
            LootRule rule = new LootRule(Enums.LootMode.FULL, Map.of("m:stone", 0.25));

            assertEquals(0.25, rule.keepChance("m:stone"));
            assertEquals(1.0, rule.keepChance("m:bone"));
        }

        /** No loot drops nothing, whatever the chances say. */
        @Test
        void keepChanceIsZeroWithoutLoot() {
            LootRule rule = new LootRule(Enums.LootMode.NONE, Map.of("m:stone", 1.0));

            assertEquals(0.0, rule.keepChance("m:stone"));
            assertEquals(0.0, rule.keepChance("m:bone"));
        }
    }
}
