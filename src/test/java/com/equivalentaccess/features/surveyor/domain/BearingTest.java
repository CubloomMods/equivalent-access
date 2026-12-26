package com.equivalentaccess.features.surveyor.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link Bearing}. */
class BearingTest {
    /** Cases for {@code from()}. */
    @Nested
    @DisplayName("Method from() behaves correctly")
    class From {
        /** South is towards growing z, which is easy to get backwards. */
        @Test
        void fromNamesTheEightDirections() {
            assertEquals("south", Bearing.from(0, 0, new StructureSpot(0, 10)).direction());
            assertEquals("north", Bearing.from(0, 0, new StructureSpot(0, -10)).direction());
            assertEquals("east", Bearing.from(0, 0, new StructureSpot(10, 0)).direction());
            assertEquals("north-west", Bearing.from(0, 0, new StructureSpot(-10, -10)).direction());
        }

        /** The message shows whole blocks. */
        @Test
        void fromRoundsTheDistance() {
            assertEquals(5, Bearing.from(0, 0, new StructureSpot(3, 4)).distance());
        }
    }
}
