package com.equivalentaccess.shared.codex;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link Fmt}. */
class FmtTest {
    /** Cases for {@code compact()}. */
    @Nested
    @DisplayName("Method compact() behaves correctly")
    class Compact {
        /** Buttons and rows have room for only a few digits. */
        @Test
        void compactShortensFromAMillion() {
            assertEquals("150,000", Fmt.compact(150_000));
            assertEquals("1.2M", Fmt.compact(1_200_000));
            assertEquals("15B", Fmt.compact(15_000_000_000L));
        }
    }

    /** Cases for {@code compactThousands()}. */
    @Nested
    @DisplayName("Method compactThousands() behaves correctly")
    class CompactThousands {
        /** The Estate rows are narrower than the shop rows. */
        @Test
        void compactThousandsShortensFromTenThousand() {
            assertEquals("1,200", Fmt.compactThousands(1_200));
            assertEquals("80k", Fmt.compactThousands(80_000));
            assertEquals("2.2M", Fmt.compactThousands(2_200_000));
        }
    }
}
