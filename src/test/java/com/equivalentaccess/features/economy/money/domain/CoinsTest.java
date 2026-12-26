package com.equivalentaccess.features.economy.money.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Enums;
import java.util.List;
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

    /** Cases for {@code pieces()}. */
    @Nested
    @DisplayName("Method pieces() behaves correctly")
    class PiecesCalls {
        /** Three copper is three coins, not a shower of them. */
        @Test
        void piecesGivesOneForEachCoin() {
            assertEquals(
                    List.of(Enums.Coin.COPPER, Enums.Coin.COPPER, Enums.Coin.COPPER),
                    Coins.pieces(3, 5));
        }

        /** A large sum shows a few of each metal it holds, highest first. */
        @Test
        void piecesCapsEachMetal() {
            assertEquals(
                    List.of(
                            Enums.Coin.GOLD,
                            Enums.Coin.GOLD,
                            Enums.Coin.SILVER,
                            Enums.Coin.SILVER,
                            Enums.Coin.COPPER),
                    Coins.pieces(141_001, 2));
        }

        /** A metal the amount lacks does not fly. */
        @Test
        void piecesLeavesOutWhatTheAmountLacks() {
            assertEquals(List.of(Enums.Coin.SILVER), Coins.pieces(100, 5));
            assertEquals(List.of(), Coins.pieces(0, 5));
            assertEquals(List.of(), Coins.pieces(-4, 5));
        }
    }
}
