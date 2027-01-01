package com.equivalentaccess.features.skills.client.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.skills.client.entities.ChipSpotEntity;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link ChipFlowCalculator}. */
class ChipFlowCalculatorTest {
    @Nested
    @DisplayName("Method spots() behaves correctly")
    class Spots {
        @Test
        void spotsPutsChipsSideBySideWhileTheyFitExactly() {
            assertEquals(
                    List.of(new ChipSpotEntity(0, 0), new ChipSpotEntity(13, 0)),
                    ChipFlowCalculator.spots(List.of(10, 10), 23, 3));
        }

        @Test
        void spotsStartsARowForAChipThatDoesNotFit() {
            assertEquals(
                    List.of(new ChipSpotEntity(0, 0), new ChipSpotEntity(0, 1)),
                    ChipFlowCalculator.spots(List.of(10, 10), 22, 3));
        }

        @Test
        void spotsGoesOnFillingTheRowAfterAWrap() {
            assertEquals(
                    List.of(
                            new ChipSpotEntity(0, 0),
                            new ChipSpotEntity(0, 1),
                            new ChipSpotEntity(13, 1)),
                    ChipFlowCalculator.spots(List.of(20, 10, 10), 23, 3));
        }

        @Test
        void spotsGivesATooWideChipItsOwnRowAndNothingForNoChips() {
            assertEquals(
                    List.of(new ChipSpotEntity(0, 0), new ChipSpotEntity(0, 1)),
                    ChipFlowCalculator.spots(List.of(40, 10), 30, 3));
            assertEquals(List.of(), ChipFlowCalculator.spots(List.of(), 30, 3));
        }
    }
}
