package com.equivalentaccess.features.income.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.IncomeConstants;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link Generator}. */
class GeneratorTest {
    /** Costs 100 and half again for each one owned. */
    private final Generator generator = new Generator("g", "G", "i", 100, 1, 1.5);

    /** Cases for {@code costOfNext()}. */
    @Nested
    @DisplayName("Method costOfNext() behaves correctly")
    class CostOfNextCalls {
        /** Each generator owned multiplies the price, rounded up. */
        @Test
        void costOfNextGrowsWithEachOwnedOne() {
            assertEquals(100, generator.costOfNext(0));
            assertEquals(225, generator.costOfNext(2));
            assertEquals(338, generator.costOfNext(3));
        }

        /** A huge count must not wrap around to a negative price. */
        @Test
        void costOfNextStaysBelowOverflow() {
            assertEquals(IncomeConstants.MOST_COPPER, generator.costOfNext(10_000));
        }
    }

    /** Cases for {@code costOf()} and {@code affordable()}. */
    @Nested
    @DisplayName("Method costOf() behaves correctly")
    class CostOfCalls {
        /** Each one is rounded up on its own, as when bought one by one. */
        @Test
        void costOfAddsEveryPriceUp() {
            assertEquals(100 + 150 + 225, generator.costOf(0, 3));
            assertEquals(0, generator.costOf(0, 0));
        }

        /** The count and the sum must agree. */
        @Test
        void affordableCountsWhatCostOfCharges() {
            assertEquals(3, generator.affordable(0, 475, 10));
            assertEquals(2, generator.affordable(0, 474, 10));
            assertEquals(1, generator.affordable(0, 475, 1));
        }
    }

    /** Doubles from 10 owned and trebles again from 25, listed out of order. */
    private final Generator bonused =
            new Generator(
                    "g",
                    "G",
                    "i",
                    1,
                    5,
                    1,
                    List.of(new GeneratorBonus(25, 3), new GeneratorBonus(10, 2)),
                    Optional.empty(),
                    Optional.empty());

    /** Cases for {@code incomeOf()}. */
    @Nested
    @DisplayName("Method incomeOf() behaves correctly")
    class IncomeOfCalls {
        /** A bonus counts from its own number, not before. */
        @Test
        void incomeOfMultipliesFromEachBonusOn() {
            assertEquals(45, bonused.incomeOf(9));
            assertEquals(100, bonused.incomeOf(10));
            assertEquals(240, bonused.incomeOf(24));
            assertEquals(750, bonused.incomeOf(25));
        }

        /** Nothing owned pays nothing. */
        @Test
        void incomeOfNoneOwnedIsZero() {
            assertEquals(0, bonused.incomeOf(0));
            assertEquals(0, bonused.incomeOf(-1));
        }

        /** A pack with huge numbers must not wrap the income around. */
        @Test
        void incomeOfStaysBelowOverflow() {
            Generator huge =
                    new Generator(
                            "g",
                            "G",
                            "i",
                            1,
                            Long.MAX_VALUE,
                            1,
                            List.of(new GeneratorBonus(1, Integer.MAX_VALUE)),
                            Optional.empty(),
                            Optional.empty());

            assertEquals(IncomeConstants.MOST_COPPER, huge.incomeOf(1_000));
        }
    }

    /** Cases for {@code sceneStage()}. */
    @Nested
    @DisplayName("Method sceneStage() behaves correctly")
    class SceneStageCalls {
        /** Without bonuses the scene grows at 10, 25 and 50. */
        @Test
        void sceneStageGrowsAtTheUsualNumbers() {
            assertEquals(1, generator.sceneStage(0));
            assertEquals(1, generator.sceneStage(9));
            assertEquals(2, generator.sceneStage(10));
            assertEquals(3, generator.sceneStage(25));
            assertEquals(4, generator.sceneStage(50));
        }

        /** A pack's own bonus numbers move the scene with them. */
        @Test
        void sceneStageFollowsTheBonuses() {
            assertEquals(2, bonused.sceneStage(10));
            assertEquals(3, bonused.sceneStage(1_000));
        }
    }

    /** Cases for {@code nextBonus()}. */
    @Nested
    @DisplayName("Method nextBonus() behaves correctly")
    class NextBonusCalls {
        /** A bonus just reached is no longer the next one. */
        @Test
        void nextBonusReturnsTheLowestCountNotReached() {
            assertEquals(Optional.of(new GeneratorBonus(10, 2)), bonused.nextBonus(9));
            assertEquals(Optional.of(new GeneratorBonus(25, 3)), bonused.nextBonus(10));
        }

        /** After the last bonus, and without any, there is none. */
        @Test
        void nextBonusIsEmptyWhenNoneIsLeft() {
            assertEquals(Optional.empty(), bonused.nextBonus(25));
            assertEquals(Optional.empty(), generator.nextBonus(0));
        }
    }
}
