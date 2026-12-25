package com.equivalentaccess.shared.money;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class PricingTest {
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
