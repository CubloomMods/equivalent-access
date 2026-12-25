package com.equivalentaccess.features.locator.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class BearingTest {
    @Nested
    @DisplayName("Method from() behaves correctly")
    class From {
        @Test
        void fromNamesTheEightDirections() {
            assertEquals("south", Bearing.from(0, 0, new StructureSpot(0, 10)).direction());
            assertEquals("north", Bearing.from(0, 0, new StructureSpot(0, -10)).direction());
            assertEquals("east", Bearing.from(0, 0, new StructureSpot(10, 0)).direction());
            assertEquals("north-west", Bearing.from(0, 0, new StructureSpot(-10, -10)).direction());
        }

        @Test
        void fromRoundsTheDistance() {
            assertEquals(5, Bearing.from(0, 0, new StructureSpot(3, 4)).distance());
        }
    }
}
