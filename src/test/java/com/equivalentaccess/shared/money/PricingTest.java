package com.equivalentaccess.shared.money;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class PricingTest {
    @Nested
    @DisplayName("Method unit() behaves correctly")
    class Unit {
        @Test
        void unitAtANegativePercentReturnsZero() {
            assertEquals(0, Pricing.unit(5, -1));
        }

        @Test
        void unitAtAHundredPercentReturnsTheValue() {
            assertEquals(256, Pricing.unit(256, 100));
        }

        @Test
        void unitWithAFractionRoundsUp() {
            assertEquals(1, Pricing.unit(1, 75));
            assertEquals(2, Pricing.unit(2, 75));
            assertEquals(1, Pricing.unit(1, 1));
        }

        @Test
        void unitWithNothingToPriceReturnsZero() {
            assertEquals(0, Pricing.unit(0, 100));
            assertEquals(0, Pricing.unit(-5, 100));
            assertEquals(0, Pricing.unit(5, 0));
        }

        @Test
        void unitWithAHugeValueStaysAtTheLargestLong() {
            assertEquals(Long.MAX_VALUE, Pricing.unit(Long.MAX_VALUE, 200));
        }

        @Test
        void unitSellingNoDearerThanBuyingNeverMakesMoney() {
            for (long value = 1; value <= 500; value++) {
                assertTrue(Pricing.unit(value, 75) <= Pricing.unit(value, 100));
                assertTrue(Pricing.unit(value, 33) <= Pricing.unit(value, 34));
            }
        }
    }

    @Nested
    @DisplayName("Method worn() behaves correctly")
    class Worn {
        @Test
        void wornWithoutDurabilityIgnoresWhatRemains() {
            assertEquals(75, Pricing.worn(100, 75, 7, 0));
            assertEquals(75, Pricing.worn(100, 75, 7, -1));
        }

        @Test
        void wornWithAHugeValueStaysAtTheLargestLong() {
            assertEquals(Long.MAX_VALUE, Pricing.worn(Long.MAX_VALUE, 200, 1, 1));
        }

        @Test
        void wornWithHalfDurabilityPaysHalfRoundedUp() {
            assertEquals(38, Pricing.worn(100, 75, 50, 100));
        }

        @Test
        void wornWithoutDurabilityPaysTheWholePrice() {
            assertEquals(75, Pricing.worn(100, 75, 0, 0));
        }

        @Test
        void wornWithNothingLeftPaysNothing() {
            assertEquals(0, Pricing.worn(100, 75, 0, 100));
        }

        @Test
        void wornWithDurabilityOutsideItsRangeIsClamped() {
            assertEquals(75, Pricing.worn(100, 75, 500, 100));
            assertEquals(0, Pricing.worn(100, 75, -1, 100));
        }
    }

    @Nested
    @DisplayName("Method total() behaves correctly")
    class Total {
        @Test
        void totalWithNegativeInputReturnsZero() {
            assertEquals(0, Pricing.total(-3, 64));
            assertEquals(0, Pricing.total(3, -1));
        }

        @Test
        void totalAtTheLargestSafePriceIsExact() {
            long unit = Long.MAX_VALUE / 3;
            assertEquals(unit * 3, Pricing.total(unit, 3));
        }

        @Test
        void totalMultipliesThePriceByTheCount() {
            assertEquals(192, Pricing.total(3, 64));
        }

        @Test
        void totalWithNothingReturnsZero() {
            assertEquals(0, Pricing.total(0, 64));
            assertEquals(0, Pricing.total(3, 0));
        }

        @Test
        void totalTooLargeStaysAtTheLargestLong() {
            assertEquals(Long.MAX_VALUE, Pricing.total(Long.MAX_VALUE / 2, 3));
        }
    }

    @Nested
    @DisplayName("Method sum() behaves correctly")
    class Sum {
        @Test
        void sumAddsTwoAmounts() {
            assertEquals(5, Pricing.sum(2, 3));
        }

        @Test
        void sumTooLargeStaysAtTheLargestLong() {
            assertEquals(Long.MAX_VALUE, Pricing.sum(Long.MAX_VALUE, 1));
        }
    }
}
