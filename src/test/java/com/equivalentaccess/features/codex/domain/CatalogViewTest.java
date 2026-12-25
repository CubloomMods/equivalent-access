package com.equivalentaccess.features.codex.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.OptionalInt;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link CatalogView}. */
class CatalogViewTest {
    @Nested
    @DisplayName("Method search() behaves correctly")
    class Search {
        private final List<String> names = List.of("Iron Ingot", "Gold Ingot", "Stone");

        @Test
        void searchIgnoresCaseAndSpacesAround() {
            assertEquals(
                    List.of("Iron Ingot", "Gold Ingot"),
                    CatalogView.search(names, n -> n, n -> n, "  INGOT "));
        }

        @Test
        void searchWithABlankQueryKeepsEverything() {
            assertEquals(names, CatalogView.search(names, n -> n, n -> n, " "));
        }

        @Test
        void searchWithoutAMatchIsEmpty() {
            assertTrue(CatalogView.search(names, n -> n, n -> n, "dirt").isEmpty());
        }
    }

    @Nested
    @DisplayName("Method search() behaves correctly with a mod")
    class SearchByMod {
        private final List<String> ids =
                List.of("create:cog", "createaddition:wire", "minecraft:cog");

        private List<String> found(String query) {
            return CatalogView.search(ids, id -> "name", id -> id, query);
        }

        @Test
        void searchByModMatchesTheStartOfTheModId() {
            assertEquals(List.of("create:cog", "createaddition:wire"), found("@Create"));
            assertEquals(List.of("createaddition:wire"), found("@createa"));
        }

        @Test
        void searchByModDoesNotMatchTheItemName() {
            assertTrue(found("@cog").isEmpty());
            assertTrue(found("@create:co").isEmpty());
        }

        @Test
        void searchByAnEmptyModKeepsEverything() {
            assertEquals(ids, found("@"));
        }
    }

    @Nested
    @DisplayName("Method order() behaves correctly")
    class Order {
        @Test
        void orderPutsFavouritesFirstThenPriceThenName() {
            List<String> ids = List.of("b5", "a5", "c9", "z1");

            List<String> ordered =
                    CatalogView.order(
                            ids, id -> id.equals("z1"), id -> id.charAt(1) - '0', id -> id);

            assertEquals(List.of("z1", "c9", "a5", "b5"), ordered);
        }
    }

    @Nested
    @DisplayName("Method affordable() behaves correctly")
    class Affordable {
        @Test
        void affordableCountsWholeItems() {
            assertEquals(3, CatalogView.affordable(35, 10));
            assertEquals(0, CatalogView.affordable(9, 10));
        }

        @Test
        void affordableWithoutAPriceIsNothing() {
            assertEquals(0, CatalogView.affordable(100, 0));
        }
    }

    @Nested
    @DisplayName("Method shownRows() behaves correctly")
    class ShownRows {
        @Test
        void shownRowsFollowTheEntries() {
            assertEquals(0, CatalogView.shownRows(0, 9, 5));
            assertEquals(1, CatalogView.shownRows(9, 9, 5));
            assertEquals(2, CatalogView.shownRows(10, 9, 5));
            assertEquals(5, CatalogView.shownRows(500, 9, 5));
        }
    }

    @Nested
    @DisplayName("Method clampRow() behaves correctly")
    class ClampRow {
        @Test
        void clampRowStopsAtTheLastRowsThatFill() {
            assertEquals(2, CatalogView.clampRow(9, 30, 5, 4));
            assertEquals(0, CatalogView.clampRow(-1, 30, 5, 4));
        }

        @Test
        void clampRowOfAShortListStaysAtTheTop() {
            assertEquals(0, CatalogView.clampRow(3, 0, 5, 4));
            assertEquals(0, CatalogView.clampRow(3, 20, 5, 4));
        }
    }

    @Nested
    @DisplayName("Method entryAt() behaves correctly")
    class EntryAt {
        @Test
        void entryAtCountsFromTheFirstRowShown() {
            assertEquals(OptionalInt.of(0), CatalogView.entryAt(0, 0, 20, 5, 4, 0, 30));
            assertEquals(OptionalInt.of(11), CatalogView.entryAt(39, 20, 20, 5, 4, 1, 30));
        }

        @Test
        void entryAtOutsideTheGridIsEmpty() {
            assertEquals(OptionalInt.empty(), CatalogView.entryAt(-1, 0, 20, 5, 4, 0, 30));
            assertEquals(OptionalInt.empty(), CatalogView.entryAt(100, 0, 20, 5, 4, 0, 30));
            assertEquals(OptionalInt.empty(), CatalogView.entryAt(0, 80, 20, 5, 4, 0, 30));
        }

        @Test
        void entryAtPastTheLastEntryIsEmpty() {
            assertEquals(OptionalInt.empty(), CatalogView.entryAt(20, 0, 20, 5, 4, 0, 1));
        }
    }
}
