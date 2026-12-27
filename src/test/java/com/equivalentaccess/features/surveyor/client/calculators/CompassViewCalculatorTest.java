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
        /** Every category starts closed. */
        @Test
        void linesStartsWithEveryCategoryClosed() {
            assertEquals(List.of("[villages]", "[ruins]"), listed());
        }

        /** The open category shows its places under its heading. */
        @Test
        void linesShowsThePlacesOfTheOpenCategory() {
            state.toggleGroup("villages");

            assertEquals(List.of("[villages]", "plains", "desert", "[ruins]"), listed());
        }

        /** The two picks narrow the list together. */
        @Test
        void linesKeepsThePickedDimensionAndSource() {
            state.pickDimension(Optional.of("x:nether"));
            assertEquals(List.of("[ruins]"), listed());

            state.pickMod(Optional.of("m"), List.of("x:nether"));
            assertEquals(List.of(), listed());
        }

        /** The player's list holds only what was bought, within the picks. */
        @Test
        void linesShowsOnlyOwnedPlacesUnderYours() {
            state.toggleYours();
            assertEquals(List.of("[villages]"), listed());

            state.pickMod(Optional.of("n"), List.of());
            assertEquals(List.of(), listed());
        }

        /** A search passes over the picks and opens every match. */
        @Test
        void linesSearchesEveryPlace() {
            state.pickDimension(Optional.of("x:over"));
            state.search("KEE");

            assertEquals(List.of("[ruins]", "keep"), listed());
        }

        /** A source narrows the list on its own. */
        @Test
        void linesKeepsThePickedSource() {
            state.pickMod(Optional.of("n"), List.of());

            assertEquals(List.of("[ruins]"), listed());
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
            state.search("plains");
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
                    List.of(Constants.Compass.FAVOURITES, "plains", "villages", "plains"),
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

    /** Cases for {@code lineAt()}. */
    @Nested
    @DisplayName("Method lineAt() behaves correctly")
    class LineAt {
        /** Three headings, one under the other. */
        private final List<CompassLineEntity> lines =
                List.of(
                        CompassLineEntity.heading("a", 1, true),
                        CompassLineEntity.heading("b", 1, true),
                        CompassLineEntity.heading("c", 1, true));

        /** The category found at this offset of a list this high. */
        private Optional<String> at(int scroll, double offset, int height) {
            return CompassViewCalculator.lineAt(lines, scroll, offset, height)
                    .map(CompassLineEntity::category);
        }

        /** A line is found over its whole height. */
        @Test
        void lineAtFindsTheLineUnderTheMouse() {
            int row = Constants.Compass.HEADING_HEIGHT;

            assertEquals(Optional.of("a"), at(0, 0, 100));
            assertEquals(Optional.of("a"), at(0, row - 1, 100));
            assertEquals(Optional.of("b"), at(0, row, 100));
        }

        /** A line cut off by the edge counts where it shows, and nowhere below. */
        @Test
        void lineAtFindsACutOffLineOnlyAboveTheEdge() {
            int height = Constants.Compass.HEADING_HEIGHT + 3;

            assertEquals(Optional.of("b"), at(0, height - 1, height));
            assertEquals(Optional.empty(), at(0, height, height));
        }

        /** Signs are lower than headings, and each counts by its own height. */
        @Test
        void lineAtMeasuresSignsAndHeadingsByTheirOwnHeights() {
            List<CompassLineEntity> mixed =
                    List.of(
                            CompassLineEntity.heading("a", 1, false),
                            CompassLineEntity.sign(rows.get(0)),
                            CompassLineEntity.heading("b", 1, true));
            int sign = Constants.Compass.HEADING_HEIGHT;
            int below = sign + Constants.Compass.SIGN_HEIGHT;

            assertEquals(
                    Optional.of(mixed.get(1)),
                    CompassViewCalculator.lineAt(mixed, 0, below - 1, 100));
            assertEquals(
                    Optional.of(mixed.get(2)), CompassViewCalculator.lineAt(mixed, 0, below, 100));
        }

        /** A scrolled list starts at its first shown line. */
        @Test
        void lineAtStartsFromTheFirstShownLine() {
            assertEquals(Optional.of("c"), at(2, 0, 100));
        }

        /** Above the list, past its last line and in an empty list there is nothing. */
        @Test
        void lineAtFindsNothingWhereThereIsNoLine() {
            assertEquals(Optional.empty(), at(0, -1, 100));
            assertEquals(Optional.empty(), at(0, 99, 100));
            assertEquals(Optional.empty(), at(9, 0, 100));
            assertEquals(Optional.empty(), CompassViewCalculator.lineAt(List.of(), 0, 0, 100));
        }
    }

    /** Cases for {@code dimensions()}, {@code mods()} and {@code choices()}. */
    @Nested
    @DisplayName("Class CompassViewCalculator behaves correctly")
    class Pickers {
        /** Each dimension and source once; a source narrows the dimensions. */
        @Test
        void dimensionsAreThoseOfThePickedSource() {
            assertEquals(
                    List.of("x:over", "x:nether"),
                    CompassViewCalculator.dimensions(rows, Optional.empty()));
            assertEquals(
                    List.of("x:nether"), CompassViewCalculator.dimensions(rows, Optional.of("n")));
            assertEquals(List.of("m", "n"), CompassViewCalculator.mods(rows));
        }

        /** A source and a category narrow the places; neither takes them all. */
        @Test
        void ofNarrowsBySourceAndCategory() {
            assertEquals(rows, CompassViewCalculator.of(rows, Optional.empty(), Optional.empty()));
            assertEquals(
                    List.of(rows.get(0), rows.get(2)),
                    CompassViewCalculator.of(rows, Optional.of("m"), Optional.of("villages")));
            assertEquals(
                    List.of(),
                    CompassViewCalculator.of(rows, Optional.of("n"), Optional.of("villages")));
        }

        /** The empty choice leads, then the named ids, then the rest by name. */
        @Test
        void choicesListsTheNamedIdsFirst() {
            assertEquals(
                    List.of(Optional.empty(), Optional.of("z"), Optional.of("a"), Optional.of("b")),
                    CompassViewCalculator.choices(
                            List.of("b", "a", "z"), "", id -> id, List.of("z")));
        }

        /** Named ids keep the order they are named in, and a search may match nothing. */
        @Test
        void choicesKeepsTheOrderOfTheNamedIds() {
            assertEquals(
                    List.of(Optional.empty(), Optional.of("c"), Optional.of("b"), Optional.of("A")),
                    CompassViewCalculator.choices(
                            List.of("A", "b", "c"), "", id -> id, List.of("c", "gone", "b")));
            assertEquals(
                    List.of(),
                    CompassViewCalculator.choices(List.of("a"), "zz", id -> id, List.of()));
        }

        /** A search keeps the names that hold the words, without the empty choice. */
        @Test
        void choicesMatchesNamesWhateverTheirCase() {
            assertEquals(
                    List.of(Optional.of("x:b")),
                    CompassViewCalculator.choices(
                            List.of("x:a", "x:b"),
                            " BEE ",
                            id -> id.endsWith("b") ? "Beehive" : "Ant",
                            List.of()));
        }
    }
}
