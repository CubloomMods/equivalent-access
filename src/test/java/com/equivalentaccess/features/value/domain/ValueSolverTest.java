package com.equivalentaccess.features.value.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.shared.money.Copper;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class ValueSolverTest {
    private static Recipe recipe(String result, int count, String... ingredients) {
        return new Recipe(result, count, List.of(ingredients).stream().map(List::of).toList());
    }

    private static Map<String, Copper> solve(Map<String, Copper> fixed, Recipe... recipes) {
        return ValueSolver.solve(fixed, Set.of(), List.of(recipes), id -> Optional.empty());
    }

    @Nested
    @DisplayName("Method solve() behaves correctly")
    class Solve {
        private final Map<String, Copper> stone = Map.of("a:stone", Copper.of(1));

        @Test
        void solveSharesTheCostOverWhatIsMade() {
            Map<String, Copper> values =
                    solve(stone, recipe("a:slab", 6, "a:stone", "a:stone", "a:stone"));

            assertEquals(Copper.of(1, 2), values.get("a:slab"));
        }

        @Test
        void solveFollowsAChainGivenInAnyOrder() {
            Map<String, Copper> values =
                    solve(
                            stone,
                            recipe("a:c", 1, "a:b", "a:b"),
                            recipe("a:b", 1, "a:stone", "a:stone"));

            assertEquals(Copper.of(4), values.get("a:c"));
        }

        @Test
        void solveTakesTheCheapestRecipeAndChoice() {
            Map<String, Copper> fixed = Map.of("a:dear", Copper.of(9), "a:cheap", Copper.of(2));
            Recipe either = new Recipe("a:x", 1, List.of(List.of("a:dear", "a:cheap", "a:none")));

            Map<String, Copper> values = solve(fixed, recipe("a:x", 1, "a:dear"), either);

            assertEquals(Copper.of(2), values.get("a:x"));
        }

        @Test
        void solveLeavesAnItemUnpricedWhileAnIngredientIs() {
            assertFalse(solve(stone, recipe("a:x", 1, "a:stone", "a:none")).containsKey("a:x"));
        }

        @Test
        void solveNeverChangesAFixedValueOrPricesAnUntradableItem() {
            Map<String, Copper> fixed = Map.of("a:stone", Copper.of(1), "a:gem", Copper.of(50));

            Map<String, Copper> values =
                    ValueSolver.solve(
                            fixed,
                            Set.of("a:no"),
                            List.of(recipe("a:gem", 1, "a:stone"), recipe("a:no", 1, "a:stone")),
                            id -> Optional.empty());

            assertEquals(fixed, values);
        }

        @Test
        void solveTakesOffWhatAnIngredientHandsBack() {
            Map<String, Copper> fixed = Map.of("a:bucket", Copper.of(90), "a:milk", Copper.of(92));

            Map<String, Copper> values =
                    ValueSolver.solve(
                            fixed,
                            Set.of(),
                            List.of(recipe("a:cake", 1, "a:milk")),
                            id -> id.equals("a:milk") ? Optional.of("a:bucket") : Optional.empty());

            assertEquals(Copper.of(2), values.get("a:cake"));
        }

        @Test
        void solveLeavesUnpricedWhatHandsBackAnUnpricedItem() {
            Map<String, Copper> values =
                    ValueSolver.solve(
                            stone,
                            Set.of(),
                            List.of(recipe("a:x", 1, "a:stone")),
                            id -> Optional.of("a:none"));

            assertFalse(values.containsKey("a:x"));
        }

        @Test
        void solveIgnoresARecipeThatCostsOrMakesNothing() {
            Map<String, Copper> values =
                    solve(stone, recipe("a:free", 1), recipe("a:none", 0, "a:stone"));

            assertEquals(stone, values);
        }

        @Test
        void solveOfRecipesThatUndoEachOtherEndsWithTheSameValues() {
            List<Recipe> recipes =
                    new ArrayList<>(
                            List.of(
                                    recipe("a:ingot", 1, "a:raw"),
                                    recipe("a:nugget", 9, "a:ingot"),
                                    recipe(
                                            "a:ingot",
                                            1,
                                            Collections.nCopies(9, "a:nugget")
                                                    .toArray(String[]::new))));
            Map<String, Copper> raw = Map.of("a:raw", Copper.of(30));
            Map<String, Copper> first =
                    ValueSolver.solve(raw, Set.of(), recipes, id -> Optional.empty());
            Collections.reverse(recipes);

            assertEquals(first, ValueSolver.solve(raw, Set.of(), recipes, id -> Optional.empty()));
            assertEquals(Copper.of(10, 3), first.get("a:nugget"));
        }

        @Test
        void solveOfAnItemThatMakesMoreOfItselfStops() {
            Map<String, Copper> values =
                    solve(stone, recipe("a:x", 1, "a:stone"), recipe("a:x", 2, "a:x"));

            assertTrue(values.get("a:x").compareTo(Copper.of(1)) < 0);
        }
    }
}
