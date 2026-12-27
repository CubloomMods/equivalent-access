package com.equivalentaccess.features.surveyor.client.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.surveyor.client.entities.CompassLineEntity;
import com.equivalentaccess.features.surveyor.client.states.CompassPageState;
import com.equivalentaccess.features.surveyor.domain.entities.CompassRowEntity;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link CompassViewCalculator}. */
class CompassViewCalculatorTest {
    /** Three places of two mods, two categories and two dimensions. */
    private final List<CompassRowEntity> rows =
            List.of(
                    row("plains", "villages", "m", "x:over", Enums.CompassStanding.STORED),
                    row("keep", "ruins", "n", "x:nether", Enums.CompassStanding.FOR_SALE),
                    row("desert", "villages", "m", "x:over", Enums.CompassStanding.FOR_SALE));

    /** The player's choices. */
    private final CompassPageState state = new CompassPageState();

    /** One place. */
    private static CompassRowEntity row(
            String id,
            String category,
            String mod,
            String dimension,
            Enums.CompassStanding standing) {
        return row(id, category, mod, dimension, standing, false);
    }

    /** One place, marked or not. */
    private static CompassRowEntity row(
            String id,
            String category,
            String mod,
            String dimension,
            Enums.CompassStanding standing,
            boolean favourite) {
        return new CompassRowEntity(
                id, Optional.empty(), 1, category, mod, List.of(dimension), standing, favourite);
    }

    /** Each line as its place's id, or its category in brackets. */
    private List<String> listed() {
        return CompassViewCalculator.lines(rows, state, CompassRowEntity::id).stream()
                .map(line ->
                        line.row().map(CompassRowEntity::id).orElse("[" + line.category() + "]"))
                .toList();
    }

    /** Cases for {@code lines()}. */
    @Nested
    @DisplayName("Method lines() behaves correctly")
    class Lines {
        /** Places sit under the heading of their category. */
        @Test
        void linesGroupsPlacesByCategory() {
            assertEquals(List.of("[villages]", "plains", "desert", "[ruins]", "keep"), listed());
        }

        /** A folded category keeps only its heading. */
        @Test
        void linesHidesTheSignsOfAFoldedCategory() {
            state.fold("villages");

            assertEquals(List.of("[villages]", "[ruins]", "keep"), listed());
        }

        /** The lit ribbons narrow the list together. */
        @Test
        void linesKeepsTheLitDimensionAndMod() {
            state.pickDimension("x:nether");
            assertEquals(List.of("[ruins]", "keep"), listed());

            state.pickMod("m");
            assertEquals(List.of(), listed());
        }

        /** The player's list holds only what was bought. */
        @Test
        void linesShowsOnlyOwnedPlacesUnderYours() {
            state.pickYours();

            assertEquals(List.of("[villages]", "plains"), listed());
        }

        /** A search passes over ribbons and folds. */
        @Test
        void linesSearchesEveryPlace() {
            state.pickDimension("x:over");
            state.fold("ruins");
            state.search("KEE");

            assertEquals(List.of("[ruins]", "keep"), listed());
        }

        /** An at sign searches by mod. */
        @Test
        void linesMatchesTheModAfterAnAtSign() {
            state.search("@n");

            assertEquals(List.of("[ruins]", "keep"), listed());
        }
    }

    /** Cases for favourites in {@code lines()}. */
    @Nested
    @DisplayName("Class CompassViewCalculator behaves correctly")
    class Favourites {
        /** A favourite is listed first and still under its own heading. */
        @Test
        void linesListsAFavouriteTwice() {
            List<CompassRowEntity> marked =
                    List.of(
                            row(
                                    "plains",
                                    "villages",
                                    "m",
                                    "x:over",
                                    Enums.CompassStanding.STORED,
                                    true));

            assertEquals(
                    List.of("favourites", "plains", "villages", "plains"),
                    CompassViewCalculator.lines(marked, state, CompassRowEntity::id).stream()
                            .map(line ->
                                    line.row().map(CompassRowEntity::id).orElse(line.category()))
                            .toList());
        }
    }

    /** Cases for {@code lastScroll()}. */
    @Nested
    @DisplayName("Method lastScroll() behaves correctly")
    class LastScroll {
        /** A list that fits does not scroll. */
        @Test
        void lastScrollIsZeroWhenEverythingFits() {
            assertEquals(
                    0,
                    CompassViewCalculator.lastScroll(
                            List.of(CompassLineEntity.heading("a", 1, true)), 100));
        }

        /** A long list scrolls until its end is in view. */
        @Test
        void lastScrollLeavesTheLastLinesInView() {
            List<CompassLineEntity> lines =
                    List.of(
                            CompassLineEntity.heading("a", 1, true),
                            CompassLineEntity.heading("b", 1, true),
                            CompassLineEntity.heading("c", 1, true));

            assertEquals(
                    1,
                    CompassViewCalculator.lastScroll(lines, Constants.Compass.HEADING_HEIGHT * 2));
        }
    }

    /** Cases for {@code dimensions()} and {@code mods()}. */
    @Nested
    @DisplayName("Class CompassViewCalculator behaves correctly")
    class RibbonLists {
        /** One ribbon for each dimension and mod. */
        @Test
        void dimensionsAndModsListEachOnce() {
            assertEquals(List.of("x:over", "x:nether"), CompassViewCalculator.dimensions(rows));
            assertEquals(List.of("m", "n"), CompassViewCalculator.mods(rows));
        }
    }
}
