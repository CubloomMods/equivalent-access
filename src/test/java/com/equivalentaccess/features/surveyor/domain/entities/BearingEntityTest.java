package com.equivalentaccess.features.surveyor.domain.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link BearingEntity}. */
class BearingEntityTest {
    /** Cases for {@code from()}. */
    @Nested
    @DisplayName("Method from() behaves correctly")
    class From {
        /** South is towards growing z, which is easy to get backwards. */
        @Test
        void fromNamesTheEightDirections() {
            assertEquals(
                    "south", BearingEntity.from(0, 0, new StructureSpotEntity(0, 10)).direction());
            assertEquals(
                    "north", BearingEntity.from(0, 0, new StructureSpotEntity(0, -10)).direction());
            assertEquals(
                    "east", BearingEntity.from(0, 0, new StructureSpotEntity(10, 0)).direction());
            assertEquals(
                    "north-west",
                    BearingEntity.from(0, 0, new StructureSpotEntity(-10, -10)).direction());
        }

        /** The message shows whole blocks. */
        @Test
        void fromRoundsTheDistance() {
            assertEquals(5, BearingEntity.from(0, 0, new StructureSpotEntity(3, 4)).distance());
        }
    }
}
