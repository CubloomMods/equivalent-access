package com.equivalentaccess.features.economy.domain.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.features.economy.domain.entities.AmountEntity;
import com.equivalentaccess.features.economy.domain.entities.RecipeEntity;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link ValueSolverCalculator}. */
class ValueSolverCalculatorTest {
    /** A recipe with one choice for each ingredient. */
    private static RecipeEntity recipe(String result, int count, String... ingredients) {
        return new RecipeEntity(
                result, count, List.of(ingredients).stream().map(List::of).toList());
    }

    /** Prices what the recipes make from these fixed values. */
    private static Map<String, AmountEntity> solve(
            Map<String, AmountEntity> fixed, RecipeEntity... recipes) {
        return ValueSolverCalculator.solve(
                fixed, Set.of(), Map.of(), List.of(recipes), id -> Optional.empty());
    }

    /** Cases for {@code solve()}. */
    @Nested
    @DisplayName("Method solve() behaves correctly")
    class Solve {
        /** One fixed value to build on. */
        private final Map<String, AmountEntity> stone = Map.of("a:stone", AmountEntity.of(1));

        /** A recipe's cost is split over its output. */
        @Test
        void solveSharesTheCostOverWhatIsMade() {
            Map<String, AmountEntity> values =
                    solve(stone, recipe("a:slab", 6, "a:stone", "a:stone", "a:stone"));

            assertEquals(AmountEntity.of(1, 2), values.get("a:slab"));
        }

        /** Prices pass down a chain whatever its order. */
        @Test
        void solveFollowsAChainGivenInAnyOrder() {
            Map<String, AmountEntity> values =
                    solve(
                            stone,
                            recipe("a:c", 1, "a:b", "a:b"),
                            recipe("a:b", 1, "a:stone", "a:stone"));

            assertEquals(AmountEntity.of(4), values.get("a:c"));
        }

        /** The cheapest way to make an item sets its price. */
        @Test
        void solveTakesTheCheapestRecipeAndChoice() {
            Map<String, AmountEntity> fixed =
                    Map.of("a:dear", AmountEntity.of(9), "a:cheap", AmountEntity.of(2));
            RecipeEntity either =
                    new RecipeEntity("a:x", 1, List.of(List.of("a:dear", "a:cheap", "a:none")));

            Map<String, AmountEntity> values = solve(fixed, recipe("a:x", 1, "a:dear"), either);

            assertEquals(AmountEntity.of(2), values.get("a:x"));
        }

        /** One unknown ingredient leaves the result unknown. */
        @Test
        void solveLeavesAnItemUnpricedWhileAnIngredientIs() {
            assertFalse(solve(stone, recipe("a:x", 1, "a:stone", "a:none")).containsKey("a:x"));
        }

        /** Solving never touches fixed or untradable items. */
        @Test
        void solveNeverChangesAFixedValueOrPricesAnUntradableItem() {
            Map<String, AmountEntity> fixed =
                    Map.of("a:stone", AmountEntity.of(1), "a:gem", AmountEntity.of(50));

            Map<String, AmountEntity> values =
                    ValueSolverCalculator.solve(
                            fixed,
                            Set.of("a:no"),
                            Map.of(),
                            List.of(recipe("a:gem", 1, "a:stone"), recipe("a:no", 1, "a:stone")),
                            id -> Optional.empty());

            assertEquals(fixed, values);
        }

        /** A returned bucket is not part of the cost. */
        @Test
        void solveTakesOffWhatAnIngredientHandsBack() {
            Map<String, AmountEntity> fixed =
                    Map.of("a:bucket", AmountEntity.of(90), "a:milk", AmountEntity.of(92));

            Map<String, AmountEntity> values =
                    ValueSolverCalculator.solve(
                            fixed,
                            Set.of(),
                            Map.of(),
                            List.of(recipe("a:cake", 1, "a:milk")),
                            id -> id.equals("a:milk") ? Optional.of("a:bucket") : Optional.empty());

            assertEquals(AmountEntity.of(2), values.get("a:cake"));
        }

        /** An unknown return leaves the result unknown. */
        @Test
        void solveLeavesUnpricedWhatHandsBackAnUnpricedItem() {
            Map<String, AmountEntity> values =
                    ValueSolverCalculator.solve(
                            stone,
                            Set.of(),
                            Map.of(),
                            List.of(recipe("a:x", 1, "a:stone")),
                            id -> Optional.of("a:none"));

            assertFalse(values.containsKey("a:x"));
        }

        /** Recipes without cost or output are skipped. */
        @Test
        void solveIgnoresARecipeThatCostsOrMakesNothing() {
            Map<String, AmountEntity> values =
                    solve(stone, recipe("a:free", 1), recipe("a:none", 0, "a:stone"));

            assertEquals(stone, values);
        }

        /** Recipes that reverse each other settle. */
        @Test
        void solveOfRecipesThatUndoEachOtherEndsWithTheSameValues() {
            List<RecipeEntity> recipes =
                    new ArrayList<>(
                            List.of(
                                    recipe("a:ingot", 1, "a:raw"),
                                    recipe("a:nugget", 9, "a:ingot"),
                                    recipe(
                                            "a:ingot",
                                            1,
                                            Collections.nCopies(9, "a:nugget")
                                                    .toArray(String[]::new))));
            Map<String, AmountEntity> raw = Map.of("a:raw", AmountEntity.of(30));
            Map<String, AmountEntity> first =
                    ValueSolverCalculator.solve(
                            raw, Set.of(), Map.of(), recipes, id -> Optional.empty());
            Collections.reverse(recipes);

            assertEquals(
                    first,
                    ValueSolverCalculator.solve(
                            raw, Set.of(), Map.of(), recipes, id -> Optional.empty()));
            assertEquals(AmountEntity.of(10, 3), first.get("a:nugget"));
        }

        /** A recipe that multiplies its own input ends. */
        @Test
        void solveOfAnItemThatMakesMoreOfItselfStops() {
            Map<String, AmountEntity> values =
                    solve(stone, recipe("a:x", 1, "a:stone"), recipe("a:x", 2, "a:x"));

            assertTrue(values.get("a:x").compareTo(AmountEntity.of(1)) < 0);
        }
    }

    /** Cases for {@code madeFrom()}. */
    @Nested
    @DisplayName("Method madeFrom() behaves correctly")
    class MadeFrom {
        /** The cheapest recipe and the cheapest choice are named. */
        @Test
        void madeFromNamesWhatTheCheapestRecipeUses() {
            List<RecipeEntity> recipes =
                    List.of(
                            new RecipeEntity("a:x", 1, List.of(List.of("a:dear"))),
                            new RecipeEntity("a:x", 1, List.of(List.of("a:dear", "a:cheap"))));
            Map<String, AmountEntity> values =
                    Map.of(
                            "a:dear", AmountEntity.of(9),
                            "a:cheap", AmountEntity.of(2),
                            "a:x", AmountEntity.of(2));

            assertEquals(
                    List.of("a:cheap"),
                    ValueSolverCalculator.madeFrom("a:x", values, recipes, id -> Optional.empty()));
        }

        /** An item no recipe accounts for names nothing. */
        @Test
        void madeFromIsEmptyWithoutAMatchingRecipe() {
            assertEquals(
                    List.of(),
                    ValueSolverCalculator.madeFrom(
                            "a:x",
                            Map.of("a:x", AmountEntity.of(2)),
                            List.of(),
                            id -> Optional.empty()));
        }
    }

    /** Cases for {@code solve()} with stand-ins. */
    @Nested
    @DisplayName("Method solve() behaves correctly with copies")
    class Copies {
        /** A copy beats the item's own value and recipes, and feeds what is made from it. */
        @Test
        void solveGivesACopyItsBasesValueAndPricesWhatUsesIt() {
            Map<String, AmountEntity> values =
                    ValueSolverCalculator.solve(
                            Map.of("a:base", AmountEntity.of(3), "a:copy", AmountEntity.of(50)),
                            Set.of(),
                            Map.of("a:copy", "a:base"),
                            List.of(
                                    new RecipeEntity("a:copy", 1, List.of(List.of("a:base"))),
                                    new RecipeEntity("a:made", 1, List.of(List.of("a:copy")))),
                            id -> Optional.empty());

            assertEquals(AmountEntity.of(3), values.get("a:copy"));
            assertEquals(AmountEntity.of(3), values.get("a:made"));
        }

        /** A copy of an item without a value has none either. */
        @Test
        void solveLeavesACopyOfAnUnpricedItemUnpriced() {
            Map<String, AmountEntity> values =
                    ValueSolverCalculator.solve(
                            Map.of("a:copy", AmountEntity.of(50)),
                            Set.of(),
                            Map.of("a:copy", "a:none"),
                            List.of(),
                            id -> Optional.empty());

            assertFalse(values.containsKey("a:copy"));
        }
    }
}
