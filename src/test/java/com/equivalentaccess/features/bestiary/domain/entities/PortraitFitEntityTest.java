package com.equivalentaccess.features.bestiary.domain.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link PortraitFitEntity}. */
class PortraitFitEntityTest {
    /** Cases for {@code of()}. */
    @Nested
    @DisplayName("Method of() behaves correctly")
    class Of {
        /** A tall model is limited by the frame's height and centred on its middle. */
        @Test
        void ofFitsATallModelToTheHeight() {
            PortraitFitEntity fit = PortraitFitEntity.of(-0.5f, 0.5f, 0, 2, 60, 98, 1);

            assertEquals(49, fit.scale());
            assertEquals(0, fit.centreX());
            assertEquals(1, fit.centreY());
        }

        /** A wide, huge model is limited by the width. */
        @Test
        void ofShrinksAHugeModelToTheWidth() {
            assertEquals(3, PortraitFitEntity.of(-10, 10, 0, 8, 60, 98, 1).scale());
        }

        /** A tiny model is enlarged, and one with no size does not become endless. */
        @Test
        void ofEnlargesATinyModel() {
            assertEquals(
                    200, PortraitFitEntity.of(-0.15f, 0.15f, 0, 0.2f, 60, 98, 1).scale(), 0.01);
            assertEquals(1200, PortraitFitEntity.of(0, 0, 0, 0, 60, 98, 1).scale(), 0.01);
        }

        /** The pack's factor comes on top. */
        @Test
        void ofAppliesThePacksFactor() {
            assertEquals(24.5, PortraitFitEntity.of(-0.5f, 0.5f, 0, 2, 60, 98, 0.5).scale(), 0.01);
        }
    }
}
