package com.equivalentaccess.features.economy.domain.formatters;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link IngredientListFormatter}. */
class IngredientListFormatterTest {
    /** Cases for {@code counted()}. */
    @Nested
    @DisplayName("Method counted() behaves correctly")
    class Counted {
        /** Repeats are counted and the first order is kept. */
        @Test
        void countedNamesEachIngredientOnce() {
            assertEquals(
                    "2 x a:plank, a:nail",
                    IngredientListFormatter.counted(List.of("a:plank", "a:nail", "a:plank")));
            assertEquals("", IngredientListFormatter.counted(List.of()));
        }
    }
}
