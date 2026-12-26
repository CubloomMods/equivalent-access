package com.equivalentaccess.features.bestiary.domain;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link Progress}. */
class ProgressTest {
    /** A modded creature with the built-in settings. */
    private static CreatureSettings settings() {
        return BestiaryRules.DEFAULT.resolve("m:x", false, CreatureOverride.NOTHING);
    }

    /** Cases for {@code revealed()}. */
    @Nested
    @DisplayName("Method revealed() behaves correctly")
    class Revealed {
        /** Any one kill shows the page. */
        @Test
        void revealedIsTrueAfterOneKillOfEitherSort() {
            assertFalse(new Progress(0, 0).revealed());
            assertTrue(new Progress(1, 0).revealed());
            assertTrue(new Progress(0, 1).revealed());
        }
    }

    /** Cases for {@code unlocks()}. */
    @Nested
    @DisplayName("Method unlocks() behaves correctly")
    class Unlocks {
        /** Sigil kills never unlock. */
        @Test
        void unlocksOnlyByKillsNobodySummoned() {
            assertFalse(new Progress(9, 100).unlocks(settings()));
            assertTrue(new Progress(10, 0).unlocks(settings()));
        }

        /** A creature without a sigil has nothing to unlock. */
        @Test
        void unlocksNothingWithoutASigil() {
            CreatureSettings off =
                    BestiaryRules.DEFAULT.resolve(
                            "minecraft:ender_dragon", false, CreatureOverride.NOTHING);

            assertFalse(new Progress(100, 0).unlocks(off));
        }
    }

    /** Cases for {@code unlockedNow()}. */
    @Nested
    @DisplayName("Method unlockedNow() behaves correctly")
    class UnlockedNow {
        /** Only the kill that reaches the minimum, and only of a creature nobody summoned. */
        @Test
        void unlockedNowIsTrueOnTheCrossingKillAlone() {
            assertFalse(new Progress(9, 0).unlockedNow(settings(), false));
            assertTrue(new Progress(10, 0).unlockedNow(settings(), false));
            assertFalse(new Progress(11, 0).unlockedNow(settings(), false));
            assertFalse(new Progress(10, 1).unlockedNow(settings(), true));
        }
    }
}
