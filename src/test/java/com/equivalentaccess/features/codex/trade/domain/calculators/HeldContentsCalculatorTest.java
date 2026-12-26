package com.equivalentaccess.features.codex.trade.domain.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Enums;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link HeldContentsCalculator}. */
class HeldContentsCalculatorTest {
    /** Cases for {@code judge()}. */
    @Nested
    @DisplayName("Method judge() behaves correctly")
    class Judge {
        /** Data that names an item counts as holding it. */
        @Test
        void judgeOfDataNamingAnItemSaysItHolds() {
            assertEquals(
                    Enums.Holding.HOLDS,
                    HeldContentsCalculator.judge(true, Optional.of(false), false));
        }

        /** An item that can report its contents is taken at its word. */
        @Test
        void judgeBelievesAnItemThatCanSay() {
            assertEquals(
                    Enums.Holding.HOLDS,
                    HeldContentsCalculator.judge(false, Optional.of(true), false));
            assertEquals(
                    Enums.Holding.EMPTY,
                    HeldContentsCalculator.judge(false, Optional.of(false), false));
        }

        /** An empty answer beside a storage id is left as unknown. */
        @Test
        void judgeOfAnEmptyAnswerWithAnIdCannotTell() {
            assertEquals(
                    Enums.Holding.UNKNOWN,
                    HeldContentsCalculator.judge(false, Optional.of(false), true));
        }

        /** A known holding wins over the doubt an id raises. */
        @Test
        void judgeOfAnItemKnownToHoldSaysSoDespiteAnId() {
            assertEquals(
                    Enums.Holding.HOLDS,
                    HeldContentsCalculator.judge(true, Optional.of(false), true));
            assertEquals(
                    Enums.Holding.HOLDS,
                    HeldContentsCalculator.judge(false, Optional.of(true), true));
        }

        /** Without an answer, only an id casts doubt. */
        @Test
        void judgeOfAnItemThatCannotSayDependsOnAnId() {
            assertEquals(
                    Enums.Holding.UNKNOWN,
                    HeldContentsCalculator.judge(false, Optional.empty(), true));
            assertEquals(
                    Enums.Holding.EMPTY,
                    HeldContentsCalculator.judge(false, Optional.empty(), false));
        }
    }
}
