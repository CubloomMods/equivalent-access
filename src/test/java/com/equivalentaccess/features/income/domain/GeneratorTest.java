package com.equivalentaccess.features.income.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
            assertEquals(1L << 61, generator.costOfNext(10_000));
        }
    }
}
