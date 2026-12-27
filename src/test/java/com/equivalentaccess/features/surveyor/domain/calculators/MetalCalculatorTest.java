package com.equivalentaccess.features.surveyor.domain.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.surveyor.domain.entities.CompassMetalsEntity;
import com.equivalentaccess.features.surveyor.domain.entities.CompassRowEntity;
import com.equivalentaccess.features.surveyor.domain.entities.MetalStandingEntity;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link MetalCalculator}. */
class MetalCalculatorTest {
    /** The standing of a group of this size with this many owned. */
    private static MetalStandingEntity standing(int owned, int total, int copper, int silver) {
        List<CompassRowEntity> rows =
                IntStream.range(0, total)
                        .mapToObj(i ->
                                new CompassRowEntity(
                                        "p" + i,
                                        Optional.empty(),
                                        1,
                                        "c",
                                        "m",
                                        List.of(),
                                        i < owned
                                                ? Enums.CompassStanding.STORED
                                                : Enums.CompassStanding.FOR_SALE,
                                        false))
                        .toList();
        return MetalCalculator.standing(rows, new CompassMetalsEntity(copper, silver));
    }

    /** The standing with the default shares. */
    private static MetalStandingEntity standing(int owned, int total) {
        return standing(owned, total, 25, 60);
    }

    /** Cases for {@code standing()}. */
    @Nested
    @DisplayName("Method standing() behaves correctly")
    class Standing {
        /** Nothing owned earns nothing, and says what copper takes. */
        @Test
        void standingIsNoneWithNothingOwned() {
            assertEquals(
                    new MetalStandingEntity(Enums.Metal.NONE, Enums.Metal.COPPER, 18),
                    standing(0, 72));
        }

        /** A share counts only once reached. */
        @Test
        void standingRoundsAShareUpToWholeCompasses() {
            assertEquals(Enums.Metal.NONE, standing(1, 6).metal());
            assertEquals(Enums.Metal.COPPER, standing(2, 6).metal());
            assertEquals(Enums.Metal.COPPER, standing(2, 4).metal());
            assertEquals(Enums.Metal.SILVER, standing(3, 4).metal());
            assertEquals(Enums.Metal.SILVER, standing(44, 72).metal());
            assertEquals(
                    new MetalStandingEntity(Enums.Metal.COPPER, Enums.Metal.SILVER, 26),
                    standing(18, 72));
        }

        /** All of a group is gold, with nothing further. */
        @Test
        void standingIsGoldWithAllOwned() {
            assertEquals(
                    new MetalStandingEntity(Enums.Metal.GOLD, Enums.Metal.NONE, 0),
                    standing(72, 72));
        }

        /** A share that takes the whole group is skipped for gold. */
        @Test
        void standingGoesStraightToGoldWhereAShareNeedsThemAll() {
            assertEquals(
                    new MetalStandingEntity(Enums.Metal.NONE, Enums.Metal.GOLD, 1), standing(0, 1));
            assertEquals(
                    new MetalStandingEntity(Enums.Metal.COPPER, Enums.Metal.GOLD, 1),
                    standing(1, 2));
        }

        /** Silver asked below copper is earned with it. */
        @Test
        void standingNeverPutsSilverBelowCopper() {
            assertEquals(Enums.Metal.NONE, standing(4, 10, 50, 20).metal());
            assertEquals(Enums.Metal.SILVER, standing(5, 10, 50, 20).metal());
        }

        /** A group of nothing has no coin and no next. */
        @Test
        void standingIsNoneForAnEmptyGroup() {
            assertEquals(
                    new MetalStandingEntity(Enums.Metal.NONE, Enums.Metal.NONE, 0), standing(0, 0));
        }

        /** From silver the next is gold. */
        @Test
        void standingAfterSilverCountsUpToGold() {
            assertEquals(
                    new MetalStandingEntity(Enums.Metal.SILVER, Enums.Metal.GOLD, 28),
                    standing(44, 72));
        }

        /** Equal shares earn silver at once, with no copper on the way. */
        @Test
        void standingSkipsCopperWhereSilverAsksTheSame() {
            assertEquals(
                    new MetalStandingEntity(Enums.Metal.NONE, Enums.Metal.SILVER, 5),
                    standing(0, 10, 50, 50));
        }
    }
}
