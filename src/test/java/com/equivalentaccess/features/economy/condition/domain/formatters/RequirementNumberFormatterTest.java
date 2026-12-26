package com.equivalentaccess.features.economy.condition.domain.formatters;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link RequirementNumberFormatter}. */
class RequirementNumberFormatterTest {

    /** Cases for {@code plain()}. */
    @Nested
    @DisplayName("Method plain() behaves correctly")
    class PlainCalls {
        /** Numbers show whole values without decimals. */
        @Test
        void plainDropsDecimalsFromWholeValues() {
            assertEquals("25", RequirementNumberFormatter.plain(25.0));
            assertEquals("0.3", RequirementNumberFormatter.plain(0.25));
            assertEquals("38.3", RequirementNumberFormatter.plain(38.27));
        }
    }
}
