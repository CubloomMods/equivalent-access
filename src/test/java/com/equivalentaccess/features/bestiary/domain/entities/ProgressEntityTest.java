package com.equivalentaccess.features.bestiary.domain.entities;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link ProgressEntity}. */
class ProgressEntityTest {
    /** A modded creature with the built-in settings. */
    private static CreatureSettingsEntity settings() {
        return BestiaryRulesEntity.DEFAULT.resolve("m:x", false, CreatureOverrideEntity.NOTHING);
    }

    /** Cases for {@code revealed()}. */
    @Nested
    @DisplayName("Method revealed() behaves correctly")
    class Revealed {
        /** Any one kill shows the page. */
        @Test
        void revealedIsTrueAfterOneKillOfEitherSort() {
            assertFalse(new ProgressEntity(0, 0).revealed());
            assertTrue(new ProgressEntity(1, 0).revealed());
            assertTrue(new ProgressEntity(0, 1).revealed());
        }
    }

    /** Cases for {@code unlocks()}. */
    @Nested
    @DisplayName("Method unlocks() behaves correctly")
    class Unlocks {
        /** Sigil kills never unlock. */
        @Test
        void unlocksOnlyByKillsNobodySummoned() {
            assertFalse(new ProgressEntity(9, 100).unlocks(settings()));
            assertTrue(new ProgressEntity(10, 0).unlocks(settings()));
        }

        /** A creature without a sigil has nothing to unlock. */
        @Test
        void unlocksNothingWithoutASigil() {
            CreatureSettingsEntity off =
                    BestiaryRulesEntity.DEFAULT.resolve(
                            "minecraft:ender_dragon", false, CreatureOverrideEntity.NOTHING);

            assertFalse(new ProgressEntity(100, 0).unlocks(off));
        }
    }

    /** Cases for {@code unlockedNow()}. */
    @Nested
    @DisplayName("Method unlockedNow() behaves correctly")
    class UnlockedNow {
        /** Only the kill that reaches the minimum, and only of a creature nobody summoned. */
        @Test
        void unlockedNowIsTrueOnTheCrossingKillAlone() {
            assertFalse(new ProgressEntity(9, 0).unlockedNow(settings(), false));
            assertTrue(new ProgressEntity(10, 0).unlockedNow(settings(), false));
            assertFalse(new ProgressEntity(11, 0).unlockedNow(settings(), false));
            assertFalse(new ProgressEntity(10, 1).unlockedNow(settings(), true));
        }
    }
}
