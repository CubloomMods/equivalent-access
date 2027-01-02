package com.equivalentaccess.features.chronicle.client.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Enums;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link BuyAmountCalculator}. */
class BuyAmountCalculatorTest {
    /** Cases for {@code of()}. */
    @Nested
    @DisplayName("Method of() behaves correctly")
    class Of {
        /** One, a handful, or all, Control winning over Shift. */
        @Test
        void ofReadsTheKeysHeld() {
            assertEquals(Enums.BuyAmount.ONE, BuyAmountCalculator.of(false, false));
            assertEquals(Enums.BuyAmount.BULK, BuyAmountCalculator.of(true, false));
            assertEquals(Enums.BuyAmount.ALL, BuyAmountCalculator.of(false, true));
            assertEquals(Enums.BuyAmount.ALL, BuyAmountCalculator.of(true, true));
        }
    }
}
