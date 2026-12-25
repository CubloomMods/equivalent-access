package com.equivalentaccess.shared.money;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class CoinTextTest {
    private static final CoinFormats FORMATS = new CoinFormats("%sg", "%ss", "%sc");

    @Nested
    @DisplayName("Method mark() behaves correctly")
    class Mark {
        @Test
        void markOfANegativeAmountMarksNothing() {
            assertEquals("{coins:0}", CoinText.mark(-1));
        }
    }

    @Nested
    @DisplayName("Method expand() behaves correctly")
    class Expand {
        @Test
        void expandWritesEveryMarkAsCoins() {
            assertEquals(
                    "Reach 1s or 2g",
                    CoinText.expand(
                            "Reach " + CoinText.mark(100) + " or " + CoinText.mark(20_000),
                            FORMATS));
        }

        @Test
        void expandLeavesOtherTextAlone() {
            assertEquals("cost $1 {coins:x}", CoinText.expand("cost $1 {coins:x}", FORMATS));
        }

        @Test
        void expandLeavesANumberTooLargeAsItIs() {
            assertEquals(
                    "{coins:9999999999999999999}",
                    CoinText.expand("{coins:9999999999999999999}", FORMATS));
        }
    }
}
