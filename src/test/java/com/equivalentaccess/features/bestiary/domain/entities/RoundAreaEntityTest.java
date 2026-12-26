package com.equivalentaccess.features.bestiary.domain.entities;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link RoundAreaEntity}. */
class RoundAreaEntityTest {
    /** A circle of radius five, cut off above its top. */
    private static final RoundAreaEntity AREA = new RoundAreaEntity(10, 10, 5, 8);

    /** Cases for {@code contains()}. */
    @Nested
    @DisplayName("Method contains() behaves correctly")
    class Contains {
        /** The middle and the rim count; a corner of the square around it does not. */
        @Test
        void containsIsRound() {
            assertTrue(AREA.contains(10, 10));
            assertTrue(AREA.contains(15, 10));
            assertFalse(AREA.contains(14, 14));
        }

        /** What is above the limit belongs to something else. */
        @Test
        void containsNothingAboveItsTop() {
            assertFalse(AREA.contains(10, 7));
        }
    }
}
