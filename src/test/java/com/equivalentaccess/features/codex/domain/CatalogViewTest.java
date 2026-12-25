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
                    CatalogView.search(names, n -> n, "  INGOT "));
        }

        @Test
        void searchWithABlankQueryKeepsEverything() {
            assertEquals(names, CatalogView.search(names, n -> n, " "));
        }

        @Test
        void searchWithoutAMatchIsEmpty() {
            assertTrue(CatalogView.search(names, n -> n, "dirt").isEmpty());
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
