package com.equivalentaccess.features.bestiary.domain.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.bestiary.domain.entities.MilestoneEntity;
import com.equivalentaccess.features.bestiary.domain.entities.StandingEntity;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link MilestoneCalculator}. */
class MilestoneCalculatorTest {
    /** Two milestones, written highest first. */
    private static final List<MilestoneEntity> LIST =
            List.of(MilestoneEntity.of(100, "Slayer", 20), MilestoneEntity.of(50, "Hunter", 10));

    /** Cases for {@code standing()}. */
    @Nested
    @DisplayName("Method standing() behaves correctly")
    class Standings {
        /** Before, between and past the milestones, in whatever order they were written. */
        @Test
        void standingNamesTheReachedAndTheNext() {
            assertEquals(
                    new StandingEntity(0, "", 0, "Hunter", 50),
                    MilestoneCalculator.standing(LIST, 49));
            assertEquals(
                    new StandingEntity(1, "Hunter", 10, "Slayer", 100),
                    MilestoneCalculator.standing(LIST, 50));
            assertEquals(
                    new StandingEntity(2, "Slayer", 20, "", 0),
                    MilestoneCalculator.standing(LIST, 500));
            assertEquals(StandingEntity.NONE, MilestoneCalculator.standing(List.of(), 500));
        }

        /** A later milestone without a discount does not take an earlier one away. */
        @Test
        void standingKeepsTheHighestDiscount() {
            List<MilestoneEntity> list =
                    List.of(MilestoneEntity.of(1, "a", 30), MilestoneEntity.of(2, "b", 0));

            assertEquals(30, MilestoneCalculator.standing(list, 2).discount());
        }
    }

    /** Cases for {@code cost()}. */
    @Nested
    @DisplayName("Method cost() behaves correctly")
    class Cost {
        /** The discount comes off the total, rounded up once. */
        @Test
        void costRoundsTheWholePurchaseUpOnce() {
            assertEquals(48, MilestoneCalculator.cost(3, 16, 0));
            assertEquals(44, MilestoneCalculator.cost(3, 16, 10));
            assertEquals(3, MilestoneCalculator.cost(3, 1, 10));
            assertEquals(1, MilestoneCalculator.cost(1, 1, 99));
        }

        /** A huge price does not wrap round. */
        @Test
        void costStaysWithinALong() {
            assertEquals(Long.MAX_VALUE, MilestoneCalculator.cost(Long.MAX_VALUE, 16, 0));
        }
    }
}
