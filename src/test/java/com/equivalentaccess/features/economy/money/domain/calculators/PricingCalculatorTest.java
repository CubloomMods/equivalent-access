package com.equivalentaccess.features.economy.money.domain.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link PricingCalculator}. */
class PricingCalculatorTest {
    /** Cases for {@code total()}. */
    @Nested
    @DisplayName("Method total() behaves correctly")
    class Total {
        /** A negative price or count totals nothing. */
        @Test
        void totalWithNegativeInputReturnsZero() {
            assertEquals(0, PricingCalculator.total(-3, 64));
            assertEquals(0, PricingCalculator.total(3, -1));
        }

        /** The largest total that fits is exact. */
        @Test
        void totalAtTheLargestSafePriceIsExact() {
            long unit = Long.MAX_VALUE / 3;
            assertEquals(unit * 3, PricingCalculator.total(unit, 3));
        }

        /** A total is price times count. */
        @Test
        void totalMultipliesThePriceByTheCount() {
            assertEquals(192, PricingCalculator.total(3, 64));
        }

        /** A zero price or count totals nothing. */
        @Test
        void totalWithNothingReturnsZero() {
            assertEquals(0, PricingCalculator.total(0, 64));
            assertEquals(0, PricingCalculator.total(3, 0));
        }

        /** A total too large stops at the largest number. */
        @Test
        void totalTooLargeStaysAtTheLargestLong() {
            assertEquals(Long.MAX_VALUE, PricingCalculator.total(Long.MAX_VALUE / 2, 3));
        }
    }

    /** Cases for {@code sum()}. */
    @Nested
    @DisplayName("Method sum() behaves correctly")
    class Sum {
        /** Two amounts add. */
        @Test
        void sumAddsTwoAmounts() {
            assertEquals(5, PricingCalculator.sum(2, 3));
        }

        /** A sum too large stops at the largest number. */
        @Test
        void sumTooLargeStaysAtTheLargestLong() {
            assertEquals(Long.MAX_VALUE, PricingCalculator.sum(Long.MAX_VALUE, 1));
        }
    }
}
