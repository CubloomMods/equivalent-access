package com.equivalentaccess.features.surveyor.client.states;

import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.equivalentaccess.core.constants.Constants;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link NeedleSetState}. */
class NeedleSetStateTest {
    /** The needles under test. */
    private final NeedleSetState needles = new NeedleSetState();

    /** Cases for {@code of()}. */
    @Nested
    @DisplayName("Method of() behaves correctly")
    class Of {
        /** One key keeps one needle, apart from another's. */
        @Test
        void ofKeepsOneNeedleForEachKey() {
            NeedleState held = needles.of("m:a");

            assertSame(held, needles.of("m:a"));
            assertNotSame(held, needles.of("m:a 7"));
        }

        /** Past the limit the longest unused is forgotten, not one used since. */
        @Test
        void ofForgetsTheLongestUnusedPastTheLimit() {
            NeedleState used = needles.of("used");
            NeedleState unused = needles.of("unused");
            for (int i = 2; i < Constants.Compass.NEEDLES_KEPT; i++) needles.of("k" + i);
            needles.of("used");
            needles.of("one more");

            assertSame(used, needles.of("used"));
            assertNotSame(unused, needles.of("unused"));
        }
    }
}
