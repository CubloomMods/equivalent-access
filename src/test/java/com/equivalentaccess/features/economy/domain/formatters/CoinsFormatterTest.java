package com.equivalentaccess.features.economy.domain.formatters;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.features.economy.domain.entities.CoinEntity;
import com.equivalentaccess.features.economy.domain.entities.MoneyEntity;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link CoinsFormatter}. */
class CoinsFormatterTest {
    /** Copper, silver and gold written as letters. */
    private static final MoneyEntity LETTERS =
            new MoneyEntity(List.of(letter("c", 1), letter("s", 100), letter("g", 10_000)));

    /** One coin, its symbol before the number. */
    private static final MoneyEntity DOLLARS =
            new MoneyEntity(List.of(new CoinEntity("Dollar", Optional.empty(), "$", true, 1)));

    /** A coin written as a letter after the number. */
    private static CoinEntity letter(String symbol, long value) {
        return new CoinEntity(symbol, Optional.empty(), symbol, false, value);
    }

    /** Cases for {@code shortens()}. */
    @Nested
    @DisplayName("Method shortens() behaves correctly")
    class Shortens {
        /** Up to four digits of the highest coin are written whole. */
        @Test
        void shortensNothingUpToFourDigitsOfTheHighestCoin() {
            assertFalse(CoinsFormatter.shortens(9_999, DOLLARS));
            assertFalse(CoinsFormatter.shortens(99_999_999, LETTERS));
            assertFalse(CoinsFormatter.shortens(-20_000, DOLLARS));
        }

        /** Past four digits of the highest coin the screen no longer says it all. */
        @Test
        void shortensPastFourDigitsOfTheHighestCoin() {
            assertTrue(CoinsFormatter.shortens(10_000, DOLLARS));
            assertTrue(CoinsFormatter.shortens(100_000_000, LETTERS));
        }
    }

    /** Cases for {@code split()}. */
    @Nested
    @DisplayName("Method split() behaves correctly")
    class Split {
        /** Amounts name only the coins they need. */
        @Test
        void splitWritesOnlyTheCoinsHeld() {
            assertEquals("5c", CoinsFormatter.split(5, LETTERS));
            assertEquals("2s 5c", CoinsFormatter.split(205, LETTERS));
            assertEquals("1g 5c", CoinsFormatter.split(10_005, LETTERS));
            assertEquals("12g 34s 56c", CoinsFormatter.split(123_456, LETTERS));
        }

        /** Nothing and less than nothing both read as none of the lowest coin. */
        @Test
        void splitOfNothingWritesZeroOfTheLowest() {
            assertEquals("0c", CoinsFormatter.split(0, LETTERS));
            assertEquals("$0", CoinsFormatter.split(-5, DOLLARS));
        }

        /** Four digits of the highest coin stay, and more are shortened on their own. */
        @Test
        void splitShortensTheHighestCoinPastFourDigits() {
            assertEquals("$9999", CoinsFormatter.split(9_999, DOLLARS));
            assertEquals("$10k", CoinsFormatter.split(10_000, DOLLARS));
            assertEquals("$12.3k", CoinsFormatter.split(12_399, DOLLARS));
            assertEquals("$123k", CoinsFormatter.split(123_999, DOLLARS));
            assertEquals("$1.2M", CoinsFormatter.split(1_250_000, DOLLARS));
            assertEquals("12.3kg", CoinsFormatter.split(123_450_607, LETTERS));
        }

        /** The largest amount still has a letter. */
        @Test
        void splitOfTheLargestAmountIsShort() {
            assertEquals("$9.2Qi", CoinsFormatter.split(Long.MAX_VALUE, DOLLARS));
        }

        /** A picture is its character of the coin font. */
        @Test
        void splitWritesAPictureAsItsCharacter() {
            assertEquals("5\u00A7f\uE003\u00A7r", CoinsFormatter.split(5, MoneyEntity.DEFAULT));
        }
    }

    /** Cases for {@code exact()}. */
    @Nested
    @DisplayName("Method exact() behaves correctly")
    class Exact {
        /** Every digit, grouped by thousands. */
        @Test
        void exactKeepsEveryDigit() {
            assertEquals("12,345", CoinsFormatter.exact(12_345, DOLLARS).get(0).number());
        }
    }

    /** Cases for {@code pieces()}. */
    @Nested
    @DisplayName("Method pieces() behaves correctly")
    class Pieces {
        /** A large sum shows a few of each coin it holds, highest first. */
        @Test
        void piecesCapsEachCoin() {
            assertEquals(
                    List.of("gold", "gold", "silver", "silver", "copper"),
                    CoinsFormatter.pieces(141_001, 2, MoneyEntity.DEFAULT));
        }

        /** A coin the amount lacks does not fly, nor does nothing. */
        @Test
        void piecesLeavesOutWhatTheAmountLacks() {
            assertEquals(List.of("silver"), CoinsFormatter.pieces(100, 5, MoneyEntity.DEFAULT));
            assertEquals(List.of(), CoinsFormatter.pieces(-4, 5, MoneyEntity.DEFAULT));
        }

        /** Text has no picture to throw. */
        @Test
        void piecesOfACoinWrittenAsTextAreNone() {
            assertEquals(List.of(), CoinsFormatter.pieces(500, 5, DOLLARS));
        }
    }
}
