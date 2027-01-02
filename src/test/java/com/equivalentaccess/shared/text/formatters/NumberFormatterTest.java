package com.equivalentaccess.shared.text.formatters;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link NumberFormatter}. */
class NumberFormatterTest {
    /** Cases for {@code compact()}. */
    @Nested
    @DisplayName("Method compact() behaves correctly")
    class Compact {
        /** Buttons and rows have room for only a few digits. */
        @Test
        void compactShortensFromAMillion() {
            assertEquals("150,000", NumberFormatter.compact(150_000));
            assertEquals("1.2M", NumberFormatter.compact(1_200_000));
            assertEquals("15B", NumberFormatter.compact(15_000_000_000L));
        }
    }

    /** Cases for {@code compactThousands()}. */
    @Nested
    @DisplayName("Method compactThousands() behaves correctly")
    class CompactThousands {
        /** The Chronicle rows are narrower than the shop rows. */
        @Test
        void compactThousandsShortensFromTenThousand() {
            assertEquals("1,200", NumberFormatter.compactThousands(1_200));
            assertEquals("80k", NumberFormatter.compactThousands(80_000));
            assertEquals("2.2M", NumberFormatter.compactThousands(2_200_000));
        }
    }
}
