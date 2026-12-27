package com.equivalentaccess.features.skills.client.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.features.skills.domain.entities.NeedEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link NeedCalculator}. */
class NeedCalculatorTest {
    /** A line about this subject, with 12 of 10. */
    private static NeedEntity need(String subject) {
        return new NeedEntity(subject, "", "", 12, 10, true);
    }

    @Nested
    @DisplayName("Method icon() behaves correctly")
    class Icon {
        @Test
        void iconFollowsTheSubjectUnlessThePackChoseOne() {
            assertEquals(
                    "minecraft:zombie_spawn_egg",
                    NeedCalculator.icon(need("killed:minecraft:zombie")));
            assertEquals(
                    "minecraft:iron_ore", NeedCalculator.icon(need("mined:minecraft:iron_ore")));
            assertEquals(
                    "minecraft:iron_pickaxe", NeedCalculator.icon(need("mined:#minecraft:logs")));
            assertEquals("minecraft:book", NeedCalculator.icon(need("fact")));
            assertEquals(
                    "mod:x",
                    NeedCalculator.icon(new NeedEntity("coins", "", "mod:x", 0, 1, false)));
        }
    }

    @Nested
    @DisplayName("Class NeedCalculator behaves correctly")
    class Numbers {
        @Test
        void haveNeverPassesWhatIsNeeded() {
            assertEquals(10, NeedCalculator.have(need("killed")));
        }

        @Test
        void isCoinsAndKeyFollowTheStatistic() {
            assertTrue(NeedCalculator.isCoins(need("income")));
            assertFalse(NeedCalculator.isCoins(need("killed")));
            assertEquals("need.walked", NeedCalculator.key(need("walked")));
            assertEquals("need.seal", NeedCalculator.key(need("rank")));
            assertEquals("", NeedCalculator.key(need("fact")));
        }
    }
}
