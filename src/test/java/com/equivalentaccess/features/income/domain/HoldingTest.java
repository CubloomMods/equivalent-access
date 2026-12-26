package com.equivalentaccess.features.income.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.IncomeConstants;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link Holding}. */
class HoldingTest {
    /** Costs 100 and half again for each one owned. */
    private final Holding holding = new Holding("g", "G", "i", 100, 1, 1.5);

    /** Cases for {@code costOfNext()}. */
    @Nested
    @DisplayName("Method costOfNext() behaves correctly")
    class CostOfNextCalls {
        /** Each holding owned multiplies the price, rounded up. */
        @Test
        void costOfNextGrowsWithEachOwnedOne() {
            assertEquals(100, holding.costOfNext(0));
            assertEquals(225, holding.costOfNext(2));
            assertEquals(338, holding.costOfNext(3));
        }

        /** A huge count must not wrap around to a negative price. */
        @Test
        void costOfNextStaysBelowOverflow() {
            assertEquals(IncomeConstants.MOST_COPPER, holding.costOfNext(10_000));
        }
    }

    /** Cases for {@code costOf()} and {@code affordable()}. */
    @Nested
    @DisplayName("Method costOf() behaves correctly")
    class CostOfCalls {
        /** Each one is rounded up on its own, as when bought one by one. */
        @Test
        void costOfAddsEveryPriceUp() {
            assertEquals(100 + 150 + 225, holding.costOf(0, 3));
            assertEquals(0, holding.costOf(0, 0));
        }

        /** The count and the sum must agree. */
        @Test
        void affordableCountsWhatCostOfCharges() {
            assertEquals(3, holding.affordable(0, 475, 10));
            assertEquals(2, holding.affordable(0, 474, 10));
            assertEquals(1, holding.affordable(0, 475, 1));
        }
    }

    /** Doubles from 10 owned and trebles again from 25, listed out of order. */
    private final Holding bonused =
            new Holding(
                    "g",
                    "G",
                    "i",
                    1,
                    5,
                    1,
                    List.of(new HoldingBonus(25, 3), new HoldingBonus(10, 2)),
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
            Holding huge =
                    new Holding(
                            "g",
                            "G",
                            "i",
                            1,
                            Long.MAX_VALUE,
                            1,
                            List.of(new HoldingBonus(1, Integer.MAX_VALUE)),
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
            assertEquals(1, holding.sceneStage(0));
            assertEquals(1, holding.sceneStage(9));
            assertEquals(2, holding.sceneStage(10));
            assertEquals(3, holding.sceneStage(25));
            assertEquals(4, holding.sceneStage(50));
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
            assertEquals(Optional.of(new HoldingBonus(10, 2)), bonused.nextBonus(9));
            assertEquals(Optional.of(new HoldingBonus(25, 3)), bonused.nextBonus(10));
        }

        /** After the last bonus, and without any, there is none. */
        @Test
        void nextBonusIsEmptyWhenNoneIsLeft() {
            assertEquals(Optional.empty(), bonused.nextBonus(25));
            assertEquals(Optional.empty(), holding.nextBonus(0));
        }
    }
}
