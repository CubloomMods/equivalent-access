package com.equivalentaccess.features.estate.domain.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Constants;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link HoldingEntity}. */
class HoldingEntityTest {
    /** Costs 100 and half again for each one owned. */
    private final HoldingEntity holding = new HoldingEntity("g", "G", "i", 100, 1, 1.5);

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
            assertEquals(Constants.Income.MOST_COPPER, holding.costOfNext(10_000));
        }
    }

    /** Cases for {@code costOf()} and {@code quote()}. */
    @Nested
    @DisplayName("Method costOf() behaves correctly")
    class CostOfCalls {
        /** Each one is rounded up on its own, as when bought one by one. */
        @Test
        void costOfAddsEveryPriceUp() {
            assertEquals(100 + 150 + 225, holding.costOf(0, 3));
            assertEquals(0, holding.costOf(0, 0));
        }

        /** The count and the sum must agree with buying one by one. */
        @Test
        void quoteCountsAndAddsUpWhatTheCopperBuys() {
            assertEquals(new QuoteEntity(3, 475), holding.quote(0, 475, 10));
            assertEquals(new QuoteEntity(2, 250), holding.quote(0, 474, 10));
            assertEquals(new QuoteEntity(1, 100), holding.quote(0, 475, 1));
            assertEquals(new QuoteEntity(0, 0), holding.quote(0, 99, 10));
        }
    }

    /** Adds a quarter from 10 owned and half from 25, listed out of order. */
    private final HoldingEntity tiered =
            new HoldingEntity(
                    "g",
                    "G",
                    "i",
                    100,
                    8,
                    2,
                    List.of(
                            new HoldingTierEntity(25, 50, Optional.of(30), Optional.of(1.0)),
                            new HoldingTierEntity(10, 25, Optional.of(20), Optional.of(1.5))),
                    Optional.empty(),
                    Optional.empty(),
                    Optional.empty());

    /** Cases for {@code incomeOf()}. */
    @Nested
    @DisplayName("Method incomeOf() behaves correctly")
    class IncomeOfCalls {
        /** Percentages add up, from their own number on. */
        @Test
        void incomeOfAddsThePercentagesReached() {
            assertEquals(72, tiered.incomeOf(9));
            assertEquals(100, tiered.incomeOf(10));
            assertEquals(350, tiered.incomeOf(25));
        }

        /** A percentage of a small income rounds down, never up. */
        @Test
        void incomeOfRoundsAPartOfACopperDown() {
            assertEquals(20, tiered.incomeOf(10) / 5);
            HoldingEntity small =
                    new HoldingEntity(
                            "g",
                            "G",
                            "i",
                            1,
                            3,
                            1,
                            List.of(
                                    new HoldingTierEntity(
                                            1, 10, Optional.empty(), Optional.empty())),
                            Optional.empty(),
                            Optional.empty(),
                            Optional.empty());

            assertEquals(3, small.incomeOf(1));
        }

        /** Nothing owned pays nothing. */
        @Test
        void incomeOfNoneOwnedIsZero() {
            assertEquals(0, tiered.incomeOf(0));
            assertEquals(0, tiered.incomeOf(-1));
        }

        /** A pack with huge numbers must not wrap the income around. */
        @Test
        void incomeOfStaysBelowOverflow() {
            HoldingEntity huge =
                    new HoldingEntity(
                            "g",
                            "G",
                            "i",
                            1,
                            Long.MAX_VALUE,
                            1,
                            List.of(
                                    new HoldingTierEntity(
                                            1,
                                            Integer.MAX_VALUE,
                                            Optional.empty(),
                                            Optional.empty())),
                            Optional.empty(),
                            Optional.empty(),
                            Optional.empty());

            assertEquals(Constants.Income.MOST_COPPER, huge.incomeOf(1_000));
        }
    }

    /** Cases for {@code costOfNext()} across tiers. */
    @Nested
    @DisplayName("Method costOfNext() behaves correctly across tiers")
    class TierCostCalls {
        /** The slower growth starts with the first buy after the tier, so nothing gets cheaper. */
        @Test
        void costOfNextUsesATiersGrowthOnlyFromItsNumberOn() {
            assertEquals(100 * 512, tiered.costOfNext(9));
            assertEquals(100 * 512 * 3 / 2, tiered.costOfNext(10));
            assertEquals(tiered.costOfNext(24), tiered.costOfNext(25));
        }
    }

    /** Cases for {@code capMinutesAt()}. */
    @Nested
    @DisplayName("Method capMinutesAt() behaves correctly")
    class CapMinutesAtCalls {
        /** Each tier reached replaces the time. */
        @Test
        void capMinutesAtTakesTheLastTierReached() {
            assertEquals(10, tiered.capMinutesAt(9, 10));
            assertEquals(20, tiered.capMinutesAt(10, 10));
            assertEquals(30, tiered.capMinutesAt(100, 10));
        }

        /** A pack that removed the cap keeps it removed. */
        @Test
        void capMinutesAtStaysZeroWithoutACap() {
            assertEquals(0, tiered.capMinutesAt(100, 0));
        }
    }

    /** Cases for {@code sceneStage()}. */
    @Nested
    @DisplayName("Method sceneStage() behaves correctly")
    class SceneStageCalls {
        /** Without tiers the scene grows at 10, 25 and 50. */
        @Test
        void sceneStageGrowsAtTheUsualNumbers() {
            assertEquals(1, holding.sceneStage(9));
            assertEquals(2, holding.sceneStage(10));
            assertEquals(3, holding.sceneStage(25));
            assertEquals(4, holding.sceneStage(50));
        }

        /** A pack's own tier numbers move the scene with them. */
        @Test
        void sceneStageFollowsTheTiers() {
            assertEquals(2, tiered.sceneStage(10));
            assertEquals(3, tiered.sceneStage(1_000));
        }
    }

    /** Cases for {@code nextTier()}. */
    @Nested
    @DisplayName("Method nextTier() behaves correctly")
    class NextTierCalls {
        /** A tier just reached is no longer the next one. */
        @Test
        void nextTierReturnsTheLowestNumberNotReached() {
            assertEquals(10, tiered.nextTier(9).orElseThrow().at());
            assertEquals(25, tiered.nextTier(10).orElseThrow().at());
        }

        /** After the last tier, and without any, there is none. */
        @Test
        void nextTierIsEmptyWhenNoneIsLeft() {
            assertEquals(Optional.empty(), tiered.nextTier(25));
            assertEquals(Optional.empty(), holding.nextTier(0));
        }
    }

    /** Cases for {@code room()}. */
    @Nested
    @DisplayName("Method room() behaves correctly")
    class RoomCalls {
        /** Holds at most three. */
        private final HoldingEntity limited =
                new HoldingEntity(
                        "g",
                        "G",
                        "i",
                        1,
                        1,
                        1,
                        List.of(),
                        Optional.empty(),
                        Optional.empty(),
                        Optional.of(3));

        /** No limit unless the pack sets one. */
        @Test
        void roomReturnsNoLimitWithoutAMaximum() {
            assertEquals(Integer.MAX_VALUE, holding.room(1_000_000));
        }

        /** A tier past the maximum is never promised, and one at it still is. */
        @Test
        void nextTierReturnsOnlyATierTheMaximumAllows() {
            HoldingTierEntity tier =
                    new HoldingTierEntity(3, 10, Optional.empty(), Optional.empty());

            assertEquals(Optional.of(tier), tiered(tier, 3).nextTier(0));
            assertEquals(Optional.empty(), tiered(tier, 2).nextTier(0));
        }

        /** A holding with one tier and that maximum. */
        private HoldingEntity tiered(HoldingTierEntity tier, int most) {
            return new HoldingEntity(
                    "g",
                    "G",
                    "i",
                    1,
                    1,
                    1,
                    List.of(tier),
                    Optional.empty(),
                    Optional.empty(),
                    Optional.of(most));
        }

        /** A lowered limit never asks for holdings back. */
        @Test
        void roomReturnsWhatIsLeftAndNeverBelowZero() {
            assertEquals(2, limited.room(1));
            assertEquals(0, limited.room(3));
            assertEquals(0, limited.room(5));
        }
    }
}
