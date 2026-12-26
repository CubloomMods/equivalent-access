package com.equivalentaccess.shared.money;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link Coins}. */
class CoinsTest {
    /** One letter for each coin. */
    private static final CoinFormats SYMBOLS = new CoinFormats("%sg", "%ss", "%sc");

    /** Cases for {@code split()}. */
    @Nested
    @DisplayName("Method split() behaves correctly")
    class Split {
        /** Amounts name only the coins they need. */
        @Test
        void splitWritesAnyMixOfCoins() {
            assertEquals("5c", Coins.split(5, SYMBOLS));
            assertEquals("2s 5c", Coins.split(205, SYMBOLS));
            assertEquals("1g 2s", Coins.split(10_200, SYMBOLS));
        }

        /** The largest amount loses nothing. */
        @Test
        void splitOfTheLargestAmountKeepsEveryCoin() {
            assertEquals("922,337,203,685,477g 58s 7c", Coins.split(Long.MAX_VALUE, SYMBOLS));
        }

        /** All three coins appear when each is held. */
        @Test
        void splitWritesEveryCoin() {
            assertEquals("12g 34s 56c", Coins.split(123_456, SYMBOLS));
        }

        /** A coin with none is not written. */
        @Test
        void splitLeavesOutEmptyCoins() {
            assertEquals("1g 5c", Coins.split(10_005, SYMBOLS));
            assertEquals("2s", Coins.split(200, SYMBOLS));
        }

        /** Nothing and less than nothing both read as no copper. */
        @Test
        void splitOfNothingWritesZeroCopper() {
            assertEquals("0c", Coins.split(0, SYMBOLS));
            assertEquals("0c", Coins.split(-5, SYMBOLS));
        }

        /** Large gold amounts are grouped by thousands. */
        @Test
        void splitSeparatesThousandsOfGold() {
            assertEquals("1,234g", Coins.split(12_340_000, SYMBOLS));
        }

        /** The wording of each coin comes from the caller. */
        @Test
        void splitUsesTheGivenFormats() {
            assertEquals("cr1 1s 1b", Coins.split(10_101, new CoinFormats("cr%s", "%ss", "%sb")));
        }
    }
}
