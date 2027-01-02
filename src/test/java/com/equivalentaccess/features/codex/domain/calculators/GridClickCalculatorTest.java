package com.equivalentaccess.features.codex.domain.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Enums;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link GridClickCalculator}. */
class GridClickCalculatorTest {
    /** Cases for {@code of()}. */
    @Nested
    @DisplayName("Method of() behaves correctly")
    class Of {
        /** What was not bought sells, on a filled cell too. */
        @Test
        void ofAnItemFromTheInventorySells() {
            assertEquals(Enums.GridClick.SELL, GridClickCalculator.of(false, false));
            assertEquals(Enums.GridClick.SELL, GridClickCalculator.of(false, true));
        }

        /** What was bought buys more on its own cell and does nothing elsewhere. */
        @Test
        void ofABoughtItemNeverSells() {
            assertEquals(Enums.GridClick.BUY, GridClickCalculator.of(true, true));
            assertEquals(Enums.GridClick.NOTHING, GridClickCalculator.of(true, false));
        }
    }
}
