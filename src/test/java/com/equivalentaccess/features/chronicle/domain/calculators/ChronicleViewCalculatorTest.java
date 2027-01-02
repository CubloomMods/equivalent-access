package com.equivalentaccess.features.chronicle.domain.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.chronicle.domain.entities.ShareEntity;
import com.equivalentaccess.features.chronicle.domain.entities.SpanEntity;
import java.util.List;
import java.util.OptionalLong;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link ChronicleViewCalculator}. */
class ChronicleViewCalculatorTest {
    /** Cases for {@code minutesFor()}. */
    @Nested
    @DisplayName("Method minutesFor() behaves correctly")
    class MinutesForCalls {
        /** A started minute is a whole wait. */
        @Test
        void minutesForRoundsUp() {
            assertEquals(OptionalLong.of(3), ChronicleViewCalculator.minutesFor(201, 100));
            assertEquals(OptionalLong.of(2), ChronicleViewCalculator.minutesFor(200, 100));
        }

        /** What is already there needs no wait, even with no income. */
        @Test
        void minutesForNothingMissingIsZero() {
            assertEquals(OptionalLong.of(0), ChronicleViewCalculator.minutesFor(-5, 0));
        }

        /** Without income the wait never ends. */
        @Test
        void minutesForNoIncomeIsEmpty() {
            assertEquals(OptionalLong.empty(), ChronicleViewCalculator.minutesFor(1, 0));
        }

        /** Huge prices must not wrap around. */
        @Test
        void minutesForTheLargestAmountStaysPositive() {
            assertEquals(
                    OptionalLong.of(Long.MAX_VALUE),
                    ChronicleViewCalculator.minutesFor(Long.MAX_VALUE, 1));
        }
    }

    /** Cases for {@code shares()}. */
    @Nested
    @DisplayName("Method shares() behaves correctly")
    class SharesCalls {
        /** Empty stories are not listed, and the fullest come first. */
        @Test
        void sharesListsWhatWaitsLargestFirst() {
            assertEquals(
                    List.of(new ShareEntity("b", 9), new ShareEntity("a", 2)),
                    ChronicleViewCalculator.shares(
                            List.of(
                                    new ShareEntity("a", 2),
                                    new ShareEntity("e", 0),
                                    new ShareEntity("b", 9)),
                            5));
        }

        /** A long list is cut, and nothing of the total is lost. */
        @Test
        void sharesAddsUpWhatDoesNotFit() {
            assertEquals(
                    List.of(new ShareEntity("c", 3), new ShareEntity("", 3)),
                    ChronicleViewCalculator.shares(
                            List.of(
                                    new ShareEntity("a", 1),
                                    new ShareEntity("b", 2),
                                    new ShareEntity("c", 3)),
                            1));
        }

        /** Nothing waiting lists nothing. */
        @Test
        void sharesOfNothingIsEmpty() {
            assertEquals(
                    List.of(), ChronicleViewCalculator.shares(List.of(new ShareEntity("a", 0)), 5));
        }
    }

    /** Cases for {@code click()}. */
    @Nested
    @DisplayName("Method click() behaves correctly")
    class ClickCalls {
        /** An owned story opens, however poor its owner. */
        @Test
        void clickOpensAnOwnedStory() {
            assertEquals(Enums.RowClick.OPEN, ChronicleViewCalculator.click(1, 100, 0));
        }

        /** The first one is bought when the balance covers it. */
        @Test
        void clickBuysTheFirstWhenAffordable() {
            assertEquals(Enums.RowClick.BUY, ChronicleViewCalculator.click(0, 100, 100));
        }

        /** A story not owned has no page to open. */
        @Test
        void clickDoesNothingWhenTheFirstIsTooDear() {
            assertEquals(Enums.RowClick.NOTHING, ChronicleViewCalculator.click(0, 100, 99));
        }
    }

    /** Cases for {@code roman()}. */
    @Nested
    @DisplayName("Method roman() behaves correctly")
    class RomanCalls {
        /** Tens and ones are written together. */
        @Test
        void romanWritesSmallNumbers() {
            assertEquals("I", ChronicleViewCalculator.roman(1));
            assertEquals("IV", ChronicleViewCalculator.roman(4));
            assertEquals("XIX", ChronicleViewCalculator.roman(19));
            assertEquals("XXXIX", ChronicleViewCalculator.roman(39));
        }

        /** What would need other letters stays readable. */
        @Test
        void romanKeepsOtherNumbersAsDigits() {
            assertEquals("0", ChronicleViewCalculator.roman(0));
            assertEquals("40", ChronicleViewCalculator.roman(40));
        }
    }

    /** Cases for {@code full()}. */
    @Nested
    @DisplayName("Method full() behaves correctly")
    class FullCalls {
        /** At the cap or past it, after a pack lowered it, there is no room. */
        @Test
        void fullIsTrueFromTheCapUp() {
            assertFalse(ChronicleViewCalculator.full(9, 10));
            assertTrue(ChronicleViewCalculator.full(10, 10));
            assertTrue(ChronicleViewCalculator.full(11, 10));
        }

        /** A story paid straight out is never full. */
        @Test
        void fullIsFalseWithoutACap() {
            assertFalse(ChronicleViewCalculator.full(5, 0));
        }
    }

    /** Cases for {@code span()}. */
    @Nested
    @DisplayName("Method span() behaves correctly")
    class SpanCalls {
        /** Each unit takes over past its longest. */
        @Test
        void spanPicksTheUnit() {
            assertEquals(
                    new SpanEntity(90, Enums.SpanUnit.MINUTES), ChronicleViewCalculator.span(90));
            assertEquals(new SpanEntity(2, Enums.SpanUnit.HOURS), ChronicleViewCalculator.span(91));
            assertEquals(
                    new SpanEntity(48, Enums.SpanUnit.HOURS),
                    ChronicleViewCalculator.span(48 * 60));
            assertEquals(
                    new SpanEntity(3, Enums.SpanUnit.DAYS),
                    ChronicleViewCalculator.span(48 * 60 + 1));
        }
    }
}
