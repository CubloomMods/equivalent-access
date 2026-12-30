package com.equivalentaccess.features.surveyor.domain.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.surveyor.domain.entities.FoundSpotEntity;
import java.util.OptionalLong;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link CompassDistanceCalculator}. */
class CompassDistanceCalculatorTest {
    /** A spot in the overworld. */
    private static final FoundSpotEntity SPOT = new FoundSpotEntity("minecraft:overworld", 30, 40);

    /** Cases for {@code of()}. */
    @Nested
    @DisplayName("Method of() behaves correctly")
    class Of {
        /** The distance is over the ground, rounded to a whole block. */
        @Test
        void ofInTheSameDimensionMeasuresOverTheGround() {
            assertEquals(
                    OptionalLong.of(50),
                    CompassDistanceCalculator.of(SPOT, "minecraft:overworld", 0, 0));
            assertEquals(
                    OptionalLong.of(0),
                    CompassDistanceCalculator.of(SPOT, "minecraft:overworld", 30.4, 40));
        }

        /** From another dimension there is no distance. */
        @Test
        void ofFromAnotherDimensionIsEmpty() {
            assertEquals(
                    OptionalLong.empty(),
                    CompassDistanceCalculator.of(SPOT, "minecraft:the_nether", 0, 0));
        }
    }
}
