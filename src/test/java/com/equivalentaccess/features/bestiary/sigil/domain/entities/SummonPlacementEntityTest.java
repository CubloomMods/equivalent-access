package com.equivalentaccess.features.bestiary.sigil.domain.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link SummonPlacementEntity}. */
class SummonPlacementEntityTest {
    /** Cases for {@code of()}. */
    @Nested
    @DisplayName("Method of() behaves correctly")
    class OfCalls {
        /** A click on the floor stands the creature on it. */
        @Test
        void ofStandsTheCreatureOnASolidBlockClickedFromAbove() {
            assertEquals(
                    new SummonPlacementEntity(true, true), SummonPlacementEntity.of(true, true));
        }

        /** A click on a wall puts the creature next to it. */
        @Test
        void ofPutsTheCreatureBesideASolidSide() {
            assertEquals(
                    new SummonPlacementEntity(true, false), SummonPlacementEntity.of(true, false));
        }

        /** Tall grass and the like are summoned into. */
        @Test
        void ofReplacesABlockThatCanBeWalkedThrough() {
            assertEquals(
                    new SummonPlacementEntity(false, false), SummonPlacementEntity.of(false, true));
        }
    }
}
