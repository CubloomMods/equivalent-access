package com.equivalentaccess.features.economy.domain.formatters;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.economy.domain.entities.CoinEntity;
import com.equivalentaccess.features.economy.domain.entities.MoneyEntity;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link CoinTextFormatter}. */
class CoinTextFormatterTest {
    /** Silver and gold written as letters. */
    private static final MoneyEntity FORMATS =
            new MoneyEntity(
                    List.of(
                            new CoinEntity("c", Optional.empty(), "c", false, 1),
                            new CoinEntity("s", Optional.empty(), "s", false, 100),
                            new CoinEntity("g", Optional.empty(), "g", false, 10_000)));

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
