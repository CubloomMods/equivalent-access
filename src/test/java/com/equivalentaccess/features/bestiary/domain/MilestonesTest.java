package com.equivalentaccess.features.bestiary.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link Milestones}. */
class MilestonesTest {
    /** Two milestones, written highest first. */
    private static final List<Milestone> LIST =
            List.of(Milestone.of(100, "Slayer", 20), Milestone.of(50, "Hunter", 10));

    /** Cases for {@code standing()}. */
    @Nested
    @DisplayName("Method standing() behaves correctly")
    class Standings {
        /** Before, between and past the milestones, in whatever order they were written. */
        @Test
        void standingNamesTheReachedAndTheNext() {
            assertEquals(new Standing(0, "", 0, "Hunter", 50), Milestones.standing(LIST, 49));
            assertEquals(
                    new Standing(1, "Hunter", 10, "Slayer", 100), Milestones.standing(LIST, 50));
            assertEquals(new Standing(2, "Slayer", 20, "", 0), Milestones.standing(LIST, 500));
            assertEquals(Standing.NONE, Milestones.standing(List.of(), 500));
        }

        /** A later milestone without a discount does not take an earlier one away. */
        @Test
        void standingKeepsTheHighestDiscount() {
            List<Milestone> list = List.of(Milestone.of(1, "a", 30), Milestone.of(2, "b", 0));

            assertEquals(30, Milestones.standing(list, 2).discount());
        }
    }

    /** Cases for {@code cost()}. */
    @Nested
    @DisplayName("Method cost() behaves correctly")
    class Cost {
        /** The discount comes off the total, rounded up once. */
        @Test
        void costRoundsTheWholePurchaseUpOnce() {
            assertEquals(48, Milestones.cost(3, 16, 0));
            assertEquals(44, Milestones.cost(3, 16, 10));
            assertEquals(3, Milestones.cost(3, 1, 10));
            assertEquals(1, Milestones.cost(1, 1, 99));
        }

        /** A huge price does not wrap round. */
        @Test
        void costStaysWithinALong() {
            assertEquals(Long.MAX_VALUE, Milestones.cost(Long.MAX_VALUE, 16, 0));
        }
    }
}
