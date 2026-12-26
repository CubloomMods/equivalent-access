package com.equivalentaccess.features.income.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Enums;
import java.util.List;
import java.util.OptionalLong;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link EstateView}. */
class EstateViewTest {
    /** Cases for {@code minutesFor()}. */
    @Nested
    @DisplayName("Method minutesFor() behaves correctly")
    class MinutesForCalls {
        /** A started minute is a whole wait. */
        @Test
        void minutesForRoundsUp() {
            assertEquals(OptionalLong.of(3), EstateView.minutesFor(201, 100));
            assertEquals(OptionalLong.of(2), EstateView.minutesFor(200, 100));
        }

        /** What is already there needs no wait, even with no income. */
        @Test
        void minutesForNothingMissingIsZero() {
            assertEquals(OptionalLong.of(0), EstateView.minutesFor(-5, 0));
        }

        /** Without income the wait never ends. */
        @Test
        void minutesForNoIncomeIsEmpty() {
            assertEquals(OptionalLong.empty(), EstateView.minutesFor(1, 0));
        }

        /** Huge prices must not wrap around. */
        @Test
        void minutesForTheLargestAmountStaysPositive() {
            assertEquals(OptionalLong.of(Long.MAX_VALUE), EstateView.minutesFor(Long.MAX_VALUE, 1));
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
                    List.of(new Share("b", 9), new Share("a", 2)),
                    EstateView.shares(
                            List.of(new Share("a", 2), new Share("e", 0), new Share("b", 9)), 5));
        }

        /** A long list is cut, and nothing of the total is lost. */
        @Test
        void sharesAddsUpWhatDoesNotFit() {
            assertEquals(
                    List.of(new Share("c", 3), new Share("", 3)),
                    EstateView.shares(
                            List.of(new Share("a", 1), new Share("b", 2), new Share("c", 3)), 1));
        }

        /** Nothing waiting lists nothing. */
        @Test
        void sharesOfNothingIsEmpty() {
            assertEquals(List.of(), EstateView.shares(List.of(new Share("a", 0)), 5));
        }
    }

    /** Cases for {@code click()}. */
    @Nested
    @DisplayName("Method click() behaves correctly")
    class ClickCalls {
        /** An owned holding opens, however poor its owner. */
        @Test
        void clickOpensAnOwnedHolding() {
            assertEquals(Enums.RowClick.OPEN, EstateView.click(1, 100, 0));
        }

        /** The first one is bought when the balance covers it. */
        @Test
        void clickBuysTheFirstWhenAffordable() {
            assertEquals(Enums.RowClick.BUY, EstateView.click(0, 100, 100));
        }

        /** A holding not owned has no page to open. */
        @Test
        void clickDoesNothingWhenTheFirstIsTooDear() {
            assertEquals(Enums.RowClick.NOTHING, EstateView.click(0, 100, 99));
        }
    }

    /** Cases for {@code roman()}. */
    @Nested
    @DisplayName("Method roman() behaves correctly")
    class RomanCalls {
        /** Tens and ones are written together. */
        @Test
        void romanWritesSmallNumbers() {
            assertEquals("I", EstateView.roman(1));
            assertEquals("IV", EstateView.roman(4));
            assertEquals("XIX", EstateView.roman(19));
            assertEquals("XXXIX", EstateView.roman(39));
        }

        /** What would need other letters stays readable. */
        @Test
        void romanKeepsOtherNumbersAsDigits() {
            assertEquals("0", EstateView.roman(0));
            assertEquals("40", EstateView.roman(40));
        }
    }

    /** Cases for {@code full()}. */
    @Nested
    @DisplayName("Method full() behaves correctly")
    class FullCalls {
        /** At the cap or past it, after a pack lowered it, there is no room. */
        @Test
        void fullIsTrueFromTheCapUp() {
            assertFalse(EstateView.full(9, 10));
            assertTrue(EstateView.full(10, 10));
            assertTrue(EstateView.full(11, 10));
        }

        /** A holding paid straight out is never full. */
        @Test
        void fullIsFalseWithoutACap() {
            assertFalse(EstateView.full(5, 0));
        }
    }

    /** Cases for {@code span()}. */
    @Nested
    @DisplayName("Method span() behaves correctly")
    class SpanCalls {
        /** Each unit takes over past its longest. */
        @Test
        void spanPicksTheUnit() {
            assertEquals(new Span(90, Enums.SpanUnit.MINUTES), EstateView.span(90));
            assertEquals(new Span(2, Enums.SpanUnit.HOURS), EstateView.span(91));
            assertEquals(new Span(48, Enums.SpanUnit.HOURS), EstateView.span(48 * 60));
            assertEquals(new Span(3, Enums.SpanUnit.DAYS), EstateView.span(48 * 60 + 1));
        }
    }
}
