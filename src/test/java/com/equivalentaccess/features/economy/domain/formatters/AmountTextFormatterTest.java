package com.equivalentaccess.features.economy.domain.formatters;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.economy.domain.entities.AmountEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link AmountTextFormatter}. */
class AmountTextFormatterTest {
    /** Cases for {@code plain()}. */
    @Nested
    @DisplayName("Method plain() behaves correctly")
    class Plain {
        /** Whole values keep every digit; fractions are cut to two places. */
        @Test
        void plainWritesAWholeNumberOrTwoPlaces() {
            assertEquals("25000", AmountTextFormatter.plain(AmountEntity.of(25000)));
            assertEquals("0.33", AmountTextFormatter.plain(AmountEntity.of(1, 3)));
            assertEquals("1.5", AmountTextFormatter.plain(AmountEntity.of(3, 2)));
            assertEquals("0.67", AmountTextFormatter.plain(AmountEntity.of(2, 3)));
        }

        /** A value too small for two places is not shown as nothing. */
        @Test
        void plainDoesNotShowASmallValueAsZero() {
            assertEquals("<0.01", AmountTextFormatter.plain(AmountEntity.of(1, 1000)));
            assertEquals("0", AmountTextFormatter.plain(AmountEntity.ZERO));
        }
    }
}
