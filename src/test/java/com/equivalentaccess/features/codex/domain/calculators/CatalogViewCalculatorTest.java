package com.equivalentaccess.features.codex.domain.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.OptionalInt;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link CatalogViewCalculator}. */
class CatalogViewCalculatorTest {
    /** Cases for {@code search()}. */
    @Nested
    @DisplayName("Method search() behaves correctly")
    class Search {
        /** Names to search. */
        private final List<String> names = List.of("Iron Ingot", "Gold Ingot", "Stone");

        /** Capitals and outer spaces do not change what matches. */
        @Test
        void searchIgnoresCaseAndSpacesAround() {
            assertEquals(
                    List.of("Iron Ingot", "Gold Ingot"),
                    CatalogViewCalculator.search(names, n -> n, n -> n, "  INGOT "));
        }

        /** A search of spaces only filters nothing. */
        @Test
        void searchWithABlankQueryKeepsEverything() {
            assertEquals(names, CatalogViewCalculator.search(names, n -> n, n -> n, " "));
        }

        /** A word no name holds leaves an empty list. */
        @Test
        void searchWithoutAMatchIsEmpty() {
            assertTrue(CatalogViewCalculator.search(names, n -> n, n -> n, "dirt").isEmpty());
        }
    }

    /** Cases for {@code search()}. */
    @Nested
    @DisplayName("Method search() behaves correctly with a mod")
    class SearchByMod {
        /** Ids from three mods. */
        private final List<String> ids =
                List.of("create:cog", "createaddition:wire", "minecraft:cog");

        /** The ids a query leaves, when every name is the same. */
        private List<String> found(String query) {
            return CatalogViewCalculator.search(ids, id -> "name", id -> id, query);
        }

        /** A mod query matches any id whose mod starts that way. */
        @Test
        void searchByModMatchesTheStartOfTheModId() {
            assertEquals(List.of("create:cog", "createaddition:wire"), found("@Create"));
            assertEquals(List.of("createaddition:wire"), found("@createa"));
        }

        /** The part after the colon is not searched as a mod. */
        @Test
        void searchByModDoesNotMatchTheItemName() {
            assertTrue(found("@cog").isEmpty());
            assertTrue(found("@create:co").isEmpty());
        }

        /** A lone at sign filters nothing. */
        @Test
        void searchByAnEmptyModKeepsEverything() {
            assertEquals(ids, found("@"));
        }
    }

    /** Cases for {@code order()}. */
    @Nested
    @DisplayName("Method order() behaves correctly")
    class Order {
        /** Pinned items lead, and each group runs by price then name. */
        @Test
        void orderPutsFavouritesFirstThenPriceThenName() {
            List<String> ids = List.of("b5", "a5", "c9", "z1");

            List<String> ordered =
                    CatalogViewCalculator.order(
                            ids, id -> id.equals("z1"), id -> id.charAt(1) - '0', id -> id);

            assertEquals(List.of("z1", "c9", "a5", "b5"), ordered);
        }
    }

    /** Cases for {@code affordable()}. */
    @Nested
    @DisplayName("Method affordable() behaves correctly")
    class Affordable {
        /** A balance buys only whole items. */
        @Test
        void affordableCountsWholeItems() {
            assertEquals(3, CatalogViewCalculator.affordable(35, 10));
            assertEquals(0, CatalogViewCalculator.affordable(9, 10));
        }

        /** An item without a price cannot be bought. */
        @Test
        void affordableWithoutAPriceIsNothing() {
            assertEquals(0, CatalogViewCalculator.affordable(100, 0));
        }
    }

    /** Cases for {@code clampRow()}. */
    @Nested
    @DisplayName("Method clampRow() behaves correctly")
    class ClampRow {
        /** Scrolling stops at both ends. */
        @Test
        void clampRowStopsAtTheLastRowsThatFill() {
            assertEquals(2, CatalogViewCalculator.clampRow(9, 30, 5, 4));
            assertEquals(0, CatalogViewCalculator.clampRow(-1, 30, 5, 4));
        }

        /** Nothing scrolls until the items overflow the rows shown. */
        @Test
        void clampRowScrollsOnlyOnceASixthRowIsNeeded() {
            assertEquals(0, CatalogViewCalculator.clampRow(1, 45, 9, 5));
            assertEquals(1, CatalogViewCalculator.clampRow(1, 46, 9, 5));
        }

        /** A list that fits never scrolls. */
        @Test
        void clampRowOfAShortListStaysAtTheTop() {
            assertEquals(0, CatalogViewCalculator.clampRow(3, 0, 5, 4));
            assertEquals(0, CatalogViewCalculator.clampRow(3, 20, 5, 4));
        }
    }

    /** Cases for {@code entryAt()}. */
    @Nested
    @DisplayName("Method entryAt() behaves correctly")
    class EntryAt {
        /** A point maps to its cell, counting the rows scrolled past. */
        @Test
        void entryAtCountsFromTheFirstRowShown() {
            assertEquals(OptionalInt.of(0), CatalogViewCalculator.entryAt(0, 0, 20, 5, 4, 0, 30));
            assertEquals(
                    OptionalInt.of(11), CatalogViewCalculator.entryAt(39, 20, 20, 5, 4, 1, 30));
        }

        /** Points left, right or below the grid hit nothing. */
        @Test
        void entryAtOutsideTheGridIsEmpty() {
            assertEquals(
                    OptionalInt.empty(), CatalogViewCalculator.entryAt(-1, 0, 20, 5, 4, 0, 30));
            assertEquals(
                    OptionalInt.empty(), CatalogViewCalculator.entryAt(100, 0, 20, 5, 4, 0, 30));
            assertEquals(
                    OptionalInt.empty(), CatalogViewCalculator.entryAt(0, 80, 20, 5, 4, 0, 30));
        }

        /** An empty cell hits nothing. */
        @Test
        void entryAtPastTheLastEntryIsEmpty() {
            assertEquals(OptionalInt.empty(), CatalogViewCalculator.entryAt(20, 0, 20, 5, 4, 0, 1));
        }
    }
}
