package com.equivalentaccess.features.surveyor.client.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link CompassArtCalculator}. */
class CompassArtCalculatorTest {
    /** Cases for {@code paths()}. */
    @Nested
    @DisplayName("Method paths() behaves correctly")
    class Paths {
        /** A look's own picture is tried before the default. */
        @Test
        void pathsTriesTheLookThenTheDefault() {
            assertEquals(
                    List.of(
                            "textures/item/compass/igloo/dial.png",
                            "textures/item/compass/default/dial.png"),
                    CompassArtCalculator.paths("igloo", "dial"));
        }

        /** A pack's typo must not crash the drawing. */
        @Test
        void pathsKeepsOnlyTheDefaultForAnIllegalName() {
            assertEquals(
                    List.of("textures/item/compass/default/case.png"),
                    CompassArtCalculator.paths("My Look", "case"));
        }
    }

    /** Cases for {@code model()}. */
    @Nested
    @DisplayName("Method model() behaves correctly")
    class Model {
        /** A look's whole model sits in the compass model folder. */
        @Test
        void modelNamesTheLooksModel() {
            assertEquals(Optional.of("item/compass/igloo"), CompassArtCalculator.model("igloo"));
        }

        /** An illegal name has no model. */
        @Test
        void modelIsEmptyForAnIllegalName() {
            assertEquals(Optional.empty(), CompassArtCalculator.model("My Look"));
        }
    }
}
