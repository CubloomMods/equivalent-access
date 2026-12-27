package com.equivalentaccess.features.surveyor.client.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.surveyor.client.entities.PlaceLayoutEntity;
import com.equivalentaccess.features.surveyor.domain.entities.PlaceFactsEntity;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link PlaceLayoutCalculator}. */
class PlaceLayoutCalculatorTest {
    /** Facts with these creatures, items and special items. */
    private static PlaceFactsEntity facts(
            List<String> residents, List<String> loot, List<String> only) {
        return new PlaceFactsEntity(Optional.empty(), residents, loot, only, Optional.empty());
    }

    /** Cases for {@code layout()}. */
    @Nested
    @DisplayName("Method layout() behaves correctly")
    class Layout {
        /** A place nothing is said of shows only its button. */
        @Test
        void layoutLeavesOutEmptyParts() {
            PlaceLayoutEntity layout = PlaceLayoutCalculator.layout(PlaceFactsEntity.NONE, 0, true);

            assertTrue(layout.residents().isEmpty() && layout.loot().isEmpty());
            assertTrue(layout.toLearn().isEmpty() && layout.only().isEmpty());
            assertEquals(Constants.Compass.BUTTON_LOWEST, layout.button());
        }

        /** Loot moves up when nobody is listed. */
        @Test
        void layoutClosesUpOverMissingResidents() {
            int without =
                    PlaceLayoutCalculator.layout(
                                    facts(List.of(), List.of("m:a"), List.of()), 1, true)
                            .loot()
                            .orElseThrow();
            int with =
                    PlaceLayoutCalculator.layout(
                                    facts(List.of("m:r"), List.of("m:a"), List.of()), 1, true)
                            .loot()
                            .orElseThrow();

            assertEquals(Constants.Compass.SECTION_HEIGHT, with - without);
        }

        /** With nobody to draw them the creatures take no room. */
        @Test
        void layoutLeavesOutCreaturesWithoutFaces() {
            assertTrue(
                    PlaceLayoutCalculator.layout(
                                    facts(List.of("m:r"), List.of(), List.of()), 0, false)
                            .residents()
                            .isEmpty());
        }

        /** The gold frame is explained only when one is drawn. */
        @Test
        void layoutExplainsTheGoldFrameOnlyForListedLoot() {
            assertTrue(
                    PlaceLayoutCalculator.layout(
                                    facts(List.of(), List.of("m:a"), List.of("m:other")), 0, true)
                            .only()
                            .isEmpty());
            assertTrue(
                    PlaceLayoutCalculator.layout(
                                    facts(List.of(), List.of("m:a"), List.of("m:a")), 0, true)
                            .only()
                            .isPresent());
        }

        /** A long page pushes the button below its usual place. */
        @Test
        void layoutKeepsTheButtonUnderEverything() {
            PlaceLayoutEntity layout =
                    PlaceLayoutCalculator.layout(
                            facts(List.of("m:r"), List.of("m:a"), List.of("m:a")), 3, true);

            assertTrue(layout.button() > layout.only().orElseThrow());
        }
    }
}
