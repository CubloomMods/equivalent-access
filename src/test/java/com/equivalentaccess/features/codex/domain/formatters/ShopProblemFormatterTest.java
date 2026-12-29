package com.equivalentaccess.features.codex.domain.formatters;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link ShopProblemFormatter}. */
class ShopProblemFormatterTest {
    /** Cases for {@code line()}. */
    @Nested
    @DisplayName("Method line() behaves correctly")
    class Line {
        /** Each kind of problem says what is wrong and where. */
        @Test
        void lineSaysWhatIsWrong() {
            assertEquals(
                    "shop 's': the item of entry 'e' does not exist or is not valid",
                    ShopProblemFormatter.line("s", "e"));
            assertEquals(
                    "shop 's': a command of entry 'e' does not parse",
                    ShopProblemFormatter.line("s", "cmd:e"));
            assertEquals(
                    "shop 's': fact 'f' has a data path that does not work",
                    ShopProblemFormatter.line("s", "fact:f"));
        }
    }
}
