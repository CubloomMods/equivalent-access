package com.equivalentaccess.shared.money;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Locale;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class CoinsTest {
    private static final CoinFormats SYMBOLS = new CoinFormats("%sg", "%ss", "%sc");

    @Nested
    @DisplayName("Method split() behaves correctly")
    class Split {
        @Test
        void splitWritesAnyMixOfCoins() {
            assertEquals("5c", Coins.split(5, SYMBOLS));
            assertEquals("2s 5c", Coins.split(205, SYMBOLS));
            assertEquals("1g 2s", Coins.split(10_200, SYMBOLS));
        }

        @Test
        void splitOfTheLargestAmountKeepsEveryCoin() {
            assertEquals("922,337,203,685,477g 58s 7c", Coins.split(Long.MAX_VALUE, SYMBOLS));
        }

        @Test
        void splitWritesEveryCoin() {
            assertEquals("12g 34s 56c", Coins.split(123_456, SYMBOLS));
        }

        @Test
        void splitLeavesOutEmptyCoins() {
            assertEquals("1g 5c", Coins.split(10_005, SYMBOLS));
            assertEquals("2s", Coins.split(200, SYMBOLS));
        }

        @Test
        void splitOfNothingWritesZeroCopper() {
            assertEquals("0c", Coins.split(0, SYMBOLS));
            assertEquals("0c", Coins.split(-5, SYMBOLS));
        }

        @Test
        void splitSeparatesThousandsOfGold() {
            assertEquals("1,234g", Coins.split(12_340_000, SYMBOLS));
        }

        @Test
        void splitUsesTheGivenFormats() {
            assertEquals("cr1 1s 1b", Coins.split(10_101, new CoinFormats("cr%s", "%ss", "%sb")));
        }
    }

    @Nested
    @DisplayName("Method decimal() behaves correctly")
    class Decimal {
        @Test
        void decimalOfNothingWritesZero() {
            assertEquals("0.0000", Coins.decimal(0, Locale.US));
            assertEquals("0.0000", Coins.decimal(-5, Locale.US));
        }

        @Test
        void decimalUsesTheSeparatorsOfTheLocale() {
            assertEquals("1,234.5600", Coins.decimal(12_345_600, Locale.US));
            assertEquals("1.234,5600", Coins.decimal(12_345_600, Locale.GERMANY));
        }

        @Test
        void decimalOfASingleCopperKeepsIt() {
            assertEquals("0.0001", Coins.decimal(1, Locale.US));
        }
    }
}
