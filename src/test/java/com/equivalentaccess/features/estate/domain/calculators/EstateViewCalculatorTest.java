package com.equivalentaccess.features.estate.domain.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.estate.domain.entities.ShareEntity;
import com.equivalentaccess.features.estate.domain.entities.SpanEntity;
import java.util.List;
import java.util.OptionalLong;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link EstateViewCalculator}. */
class EstateViewCalculatorTest {
    /** Cases for {@code minutesFor()}. */
    @Nested
    @DisplayName("Method minutesFor() behaves correctly")
    class MinutesForCalls {
        /** A started minute is a whole wait. */
        @Test
        void minutesForRoundsUp() {
            assertEquals(OptionalLong.of(3), EstateViewCalculator.minutesFor(201, 100));
            assertEquals(OptionalLong.of(2), EstateViewCalculator.minutesFor(200, 100));
        }

        /** What is already there needs no wait, even with no income. */
        @Test
        void minutesForNothingMissingIsZero() {
            assertEquals(OptionalLong.of(0), EstateViewCalculator.minutesFor(-5, 0));
        }

        /** Without income the wait never ends. */
        @Test
        void minutesForNoIncomeIsEmpty() {
            assertEquals(OptionalLong.empty(), EstateViewCalculator.minutesFor(1, 0));
        }

        /** Huge prices must not wrap around. */
        @Test
        void minutesForTheLargestAmountStaysPositive() {
            assertEquals(
                    OptionalLong.of(Long.MAX_VALUE),
                    EstateViewCalculator.minutesFor(Long.MAX_VALUE, 1));
        }
    }

    /** Cases for {@code shares()}. */
    @Nested
    @DisplayName("Method shares() behaves correctly")
    class SharesCalls {
        /** Empty holdings are not listed, and the fullest come first. */
        @Test
        void sharesListsWhatWaitsLargestFirst() {
            assertEquals(
                    List.of(new ShareEntity("b", 9), new ShareEntity("a", 2)),
                    EstateViewCalculator.shares(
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
                    EstateViewCalculator.shares(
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
                    List.of(), EstateViewCalculator.shares(List.of(new ShareEntity("a", 0)), 5));
        }
    }

    /** Cases for {@code click()}. */
    @Nested
    @DisplayName("Method click() behaves correctly")
    class ClickCalls {
        /** An owned holding opens, however poor its owner. */
        @Test
        void clickOpensAnOwnedHolding() {
            assertEquals(Enums.RowClick.OPEN, EstateViewCalculator.click(1, 100, 0));
        }

        /** The first one is bought when the balance covers it. */
        @Test
        void clickBuysTheFirstWhenAffordable() {
            assertEquals(Enums.RowClick.BUY, EstateViewCalculator.click(0, 100, 100));
        }

        /** A holding not owned has no page to open. */
        @Test
        void clickDoesNothingWhenTheFirstIsTooDear() {
            assertEquals(Enums.RowClick.NOTHING, EstateViewCalculator.click(0, 100, 99));
        }
    }

    /** Cases for {@code roman()}. */
    @Nested
    @DisplayName("Method roman() behaves correctly")
    class RomanCalls {
        /** Tens and ones are written together. */
        @Test
        void romanWritesSmallNumbers() {
            assertEquals("I", EstateViewCalculator.roman(1));
            assertEquals("IV", EstateViewCalculator.roman(4));
            assertEquals("XIX", EstateViewCalculator.roman(19));
            assertEquals("XXXIX", EstateViewCalculator.roman(39));
        }

        /** What would need other letters stays readable. */
        @Test
        void romanKeepsOtherNumbersAsDigits() {
            assertEquals("0", EstateViewCalculator.roman(0));
            assertEquals("40", EstateViewCalculator.roman(40));
        }
    }

    /** Cases for {@code full()}. */
    @Nested
    @DisplayName("Method full() behaves correctly")
    class FullCalls {
        /** At the cap or past it, after a pack lowered it, there is no room. */
        @Test
        void fullIsTrueFromTheCapUp() {
            assertFalse(EstateViewCalculator.full(9, 10));
            assertTrue(EstateViewCalculator.full(10, 10));
            assertTrue(EstateViewCalculator.full(11, 10));
        }

        /** A holding paid straight out is never full. */
        @Test
        void fullIsFalseWithoutACap() {
            assertFalse(EstateViewCalculator.full(5, 0));
        }
    }

    /** Cases for {@code span()}. */
    @Nested
    @DisplayName("Method span() behaves correctly")
    class SpanCalls {
        /** Each unit takes over past its longest. */
        @Test
        void spanPicksTheUnit() {
            assertEquals(new SpanEntity(90, Enums.SpanUnit.MINUTES), EstateViewCalculator.span(90));
            assertEquals(new SpanEntity(2, Enums.SpanUnit.HOURS), EstateViewCalculator.span(91));
            assertEquals(
                    new SpanEntity(48, Enums.SpanUnit.HOURS), EstateViewCalculator.span(48 * 60));
            assertEquals(
                    new SpanEntity(3, Enums.SpanUnit.DAYS), EstateViewCalculator.span(48 * 60 + 1));
        }
    }
}
