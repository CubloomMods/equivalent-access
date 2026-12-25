package com.equivalentaccess.features.trade.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Enums;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class HeldContentsTest {
    @Nested
    @DisplayName("Method judge() behaves correctly")
    class Judge {
        @Test
        void judgeOfDataNamingAnItemSaysItHolds() {
            assertEquals(Enums.Holding.HOLDS, HeldContents.judge(true, Optional.of(false), false));
        }

        @Test
        void judgeBelievesAnItemThatCanSay() {
            assertEquals(Enums.Holding.HOLDS, HeldContents.judge(false, Optional.of(true), false));
            assertEquals(Enums.Holding.EMPTY, HeldContents.judge(false, Optional.of(false), false));
        }

        @Test
        void judgeOfAnEmptyAnswerWithAnIdCannotTell() {
            assertEquals(
                    Enums.Holding.UNKNOWN, HeldContents.judge(false, Optional.of(false), true));
        }

        @Test
        void judgeOfAnItemKnownToHoldSaysSoDespiteAnId() {
            assertEquals(Enums.Holding.HOLDS, HeldContents.judge(true, Optional.of(false), true));
            assertEquals(Enums.Holding.HOLDS, HeldContents.judge(false, Optional.of(true), true));
        }

        @Test
        void judgeOfAnItemThatCannotSayDependsOnAnId() {
            assertEquals(Enums.Holding.UNKNOWN, HeldContents.judge(false, Optional.empty(), true));
            assertEquals(Enums.Holding.EMPTY, HeldContents.judge(false, Optional.empty(), false));
        }
    }
}
