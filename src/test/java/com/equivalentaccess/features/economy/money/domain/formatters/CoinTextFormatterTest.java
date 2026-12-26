package com.equivalentaccess.features.economy.money.domain.formatters;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.economy.money.domain.entities.CoinFormatsEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link CoinTextFormatter}. */
class CoinTextFormatterTest {
    /** One letter for each coin. */
    private static final CoinFormatsEntity FORMATS = new CoinFormatsEntity("%sg", "%ss", "%sc");

    /** Cases for {@code mark()}. */
    @Nested
    @DisplayName("Method mark() behaves correctly")
    class Mark {
        /** A negative amount is marked as zero. */
        @Test
        void markOfANegativeAmountMarksNothing() {
            assertEquals("{coins:0}", CoinTextFormatter.mark(-1));
        }
    }

    /** Cases for {@code expand()}. */
    @Nested
    @DisplayName("Method expand() behaves correctly")
    class Expand {
        /** Each mark in a text becomes coins. */
        @Test
        void expandWritesEveryMarkAsCoins() {
            assertEquals(
                    "Reach 1s or 2g",
                    CoinTextFormatter.expand(
                            "Reach "
                                    + CoinTextFormatter.mark(100)
                                    + " or "
                                    + CoinTextFormatter.mark(20_000),
                            FORMATS));
        }

        /** Text that only looks like a mark stays. */
        @Test
        void expandLeavesOtherTextAlone() {
            assertEquals(
                    "cost $1 {coins:x}", CoinTextFormatter.expand("cost $1 {coins:x}", FORMATS));
        }

        /** A number past the largest amount is left as written. */
        @Test
        void expandLeavesANumberTooLargeAsItIs() {
            assertEquals(
                    "{coins:9999999999999999999}",
                    CoinTextFormatter.expand("{coins:9999999999999999999}", FORMATS));
        }
    }
}
